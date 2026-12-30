package com.quantia.infrastructure.telegram;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.ComandoTelegramPort;
import com.quantia.application.port.output.FilaMensagensPort;
import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.infrastructure.database.entities.TarefaTelegramEntity;
import com.quantia.infrastructure.database.enums.EstadoTarefaTelegramEnum;
import com.quantia.infrastructure.database.repository.TarefaTelegramRepository;
import com.quantia.infrastructure.idempotency.ContextoExecucao;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.LongAdder;

/**
 * Fila persistente com um worker para conversas e outro para comandos.
 */
@Service
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class FilaTelegram implements FilaMensagensPort {

    private static final Logger log = LoggerFactory.getLogger(FilaTelegram.class);

    private static final int MAX_CARACTERES_MENSAGEM = 16_000;
    private static final int MAX_TENTATIVAS_ENVIO = 5;
    private static final long ESPERA_INICIAL_REENVIO_SEGUNDOS = 5;
    private static final long ESPERA_MAXIMA_REENVIO_SEGUNDOS = 300;
    private static final PageRequest PRIMEIRA_TAREFA = PageRequest.of(0, 1);
    private static final PageRequest LOTE_RESPOSTAS = PageRequest.of(0, 20);

    private final TarefaTelegramRepository tarefas;

    private final OperacoesIdempotentes operacoes;

    private final ComandoTelegramPort comandos;

    private final ChatbotUseCase chatbot;

    private final MessageSenderPort sender;

    private final TransactionTemplate tx;

    private final int capacidade;

    private final String prefixoBot;

    private final Set<Long> enviosEmCurso = ConcurrentHashMap.newKeySet();

    private final ExecutorService workers = Executors.newFixedThreadPool(2);

    private final AtomicBoolean normalOcupado = new AtomicBoolean();

    private final AtomicBoolean rapidoOcupado = new AtomicBoolean();

    private volatile boolean encerrado;

    private final LongAdder concluidas = new LongAdder();

    private final LongAdder falhas = new LongAdder();

    public FilaTelegram(TarefaTelegramRepository tarefas,
                        OperacoesIdempotentes operacoes,
                        ComandoTelegramPort comandos,
                        ChatbotUseCase chatbot,
                        MessageSenderPort sender,
                        PlatformTransactionManager manager,
                        @Value("${quantia.telegram.fila-capacidade:100}") int capacidade,
                        @Value("${telegram.secret:}") String token) {
        if (capacidade < 1) {
            throw new IllegalArgumentException("Capacidade da fila deve ser positiva");
        }

        this.tarefas = tarefas;
        this.operacoes = operacoes;
        this.comandos = comandos;
        this.chatbot = chatbot;
        this.sender = sender;
        this.tx = new TransactionTemplate(manager);
        this.capacidade = capacidade;
        this.prefixoBot = token.split(":", 2)[0] + ":";
    }

    @PostConstruct
    public void recuperar() {
        recuperar(null);
    }

    private void recuperar(Boolean rapida) {
        tx.executeWithoutResult(status -> tarefas.recuperarInterrompidas(rapida, prefixoBot + "%",
            EstadoTarefaTelegramEnum.PENDENTE, EstadoTarefaTelegramEnum.EXECUTANDO));
    }

    /** Só confirma ao Telegram mensagens que já estão no banco. */
    @Override
    public synchronized boolean receber(Integer updateId, Long usuario, Long chat, String mensagem) {
        if (encerrado || updateId == null
                || usuario == null || chat == null
                || mensagem == null || mensagem.length() > MAX_CARACTERES_MENSAGEM) {
            return false;
        }

        String chave = prefixoBot + updateId;
        if (tarefas.existsByChave(chave)) {
            return true;
        }
        if (totalPendentes() >= capacidade) {
            return false;
        }

        enfileirar(chave, usuario, chat, mensagem);
        despachar();
        return true;
    }

    private void enfileirar(String chave, Long usuario, Long chat, String mensagem) {
        var tarefa = new TarefaTelegramEntity();
        var agora = LocalDateTime.now();
        tarefa.setChave(chave);
        tarefa.setUsuarioTelegram(usuario);
        tarefa.setChatId(chat);
        tarefa.setMensagem(mensagem);
        tarefa.setRapida(mensagem.startsWith("/"));
        tarefa.setEstado(EstadoTarefaTelegramEnum.PENDENTE);
        tarefa.setCriadaEm(agora);
        tarefa.setProximaTentativa(agora);

        try {
            tx.executeWithoutResult(status -> tarefas.saveAndFlush(tarefa));
        } catch (DataIntegrityViolationException exception) {
            if (!tarefas.existsByChave(chave)) {
                throw exception;
            }
        }
    }

    @Scheduled(fixedDelayString = "${quantia.telegram.recuperacao-ms:5000}")
    public void despachar() {
        iniciarFila(false);
        iniciarFila(true);
    }

    private void iniciarFila(boolean rapida) {
        AtomicBoolean ocupado = rapida ? rapidoOcupado : normalOcupado;
        if (encerrado || !ocupado.compareAndSet(false, true)) {
            return;
        }

        try {
            workers.execute(() -> processarFila(rapida, ocupado));
        } catch (RejectedExecutionException exception) {
            ocupado.set(false);
        }
    }

    private void processarFila(boolean rapida, AtomicBoolean ocupado) {
        try {
            recuperar(rapida);
            processarPendentes(rapida);
            if (!rapida && !encerrado) {
                reenviarRespostas();
            }
        } catch (RuntimeException exception) {
            log.warn("Falha no processamento da fila: {}", exception.getClass().getSimpleName());
            return;
        } finally {
            ocupado.set(false);
        }

        retomarFilaSeNecessario(rapida);
    }

    private void retomarFilaSeNecessario(boolean rapida) {
        try {
            // Uma mensagem pode chegar antes de o worker ser liberado.
            if (!encerrado && !buscarProximasTarefas(rapida).isEmpty()) {
                iniciarFila(rapida);
            }
        } catch (RuntimeException exception) {
            log.warn("Falha ao consultar tarefas pendentes: {}", exception.getClass().getSimpleName());
        }
    }

    private void processarPendentes(boolean rapida) {
        while (!encerrado) {
            var ids = buscarProximasTarefas(rapida);
            if (ids.isEmpty()) {
                return;
            }

            var tarefa = reservar(ids.getFirst());
            if (tarefa != null) {
                executar(tarefa);
                iniciarFila(!rapida);
            }
        }
    }

    private List<Long> buscarProximasTarefas(boolean rapida) {
        return tarefas.proximas(prefixoBot + "%", rapida, EstadoTarefaTelegramEnum.PENDENTE,
            EstadoTarefaTelegramEnum.CONCLUIDA, PRIMEIRA_TAREFA);
    }

    private TarefaTelegramEntity reservar(Long id) {
        return tx.execute(status -> {
            var tarefa = tarefas.bloquear(id).orElse(null);
            if (tarefa == null || tarefa.getEstado() != EstadoTarefaTelegramEnum.PENDENTE) {
                return null;
            }

            tarefa.setEstado(EstadoTarefaTelegramEnum.EXECUTANDO);
            return tarefa;
        });
    }

    private void executar(TarefaTelegramEntity tarefa) {
        long inicio = System.nanoTime();
        String resposta = responder(tarefa);
        String texto = resposta == null ? "Não obtive uma resposta. Pode tentar novamente?" : resposta;
        concluirTarefa(tarefa.getId(), texto);

        concluidas.increment();
        log.info("tarefa_concluida id={} duracao_ms={} via={}", tarefa.getId(),
            (System.nanoTime() - inicio) / 1_000_000, tarefa.isRapida() ? "rapida" : "normal");
        entregar(tarefa.getId());
    }

    private String responder(TarefaTelegramEntity tarefa) {
        String chave = tarefa.getChave();
        ContextoExecucao.definir(chave);

        try {
            var anteriores = operacoes.resultados(chave);
            if (!anteriores.isEmpty()) {
                // Não pedir ao modelo que planeje novamente uma tarefa parcialmente confirmada.
                return String.join("\n", anteriores) + "\n"
                        + "Recuperei os resultados registrados. Se faltou alguma etapa,"
                        + " informe o que deseja concluir.";
            }

            String mensagem = tarefa.getMensagem();
            Long usuario = tarefa.getUsuarioTelegram();
            Long chat = tarefa.getChatId();
            if (mensagem.startsWith("/")) {
                return comandos.execute(mensagem, usuario, chat);
            }
            return chatbot.execute(usuario, chat, mensagem);
        } catch (RuntimeException exception) {
            falhas.increment();
            var resultados = operacoes.resultados(chave);
            log.warn("Falha na tarefa {}: {}", tarefa.getId(), exception.getClass().getSimpleName());
            return resultados.isEmpty() ? "Não foi possível concluir seu pedido agora. Tente novamente."
                : String.join("\n", resultados) + "\n" + "As etapas acima foram registradas; não consegui concluir o"
                        + " restante do pedido.";
        } finally {
            ContextoExecucao.limpar();
        }
    }

    private void concluirTarefa(Long id, String resposta) {
        tx.executeWithoutResult(status -> {
            var tarefa = tarefas.bloquear(id).orElseThrow();
            tarefa.setResposta(resposta);
            tarefa.setEstado(EstadoTarefaTelegramEnum.CONCLUIDA);
            tarefa.setProximaTentativa(LocalDateTime.now());
            tarefas.save(tarefa);
        });
    }

    private void reenviarRespostas() {
        for (Long id : tarefas.buscarRespostasPendentes(prefixoBot, EstadoTarefaTelegramEnum.CONCLUIDA,
            MAX_TENTATIVAS_ENVIO, LocalDateTime.now(), LOTE_RESPOSTAS)) {
            entregar(id);
        }
    }

    private void entregar(Long id) {
        if (!enviosEmCurso.add(id)) {
            return;
        }

        try {
            var tarefa = tarefas.findById(id).orElseThrow();
            if (tarefa.isEntregue()
                    || tarefa.getTentativasEnvio() >= MAX_TENTATIVAS_ENVIO
                    || tarefa.getProximaTentativa().isAfter(LocalDateTime.now())) {
                return;
            }

            boolean entregue = enviarAoTelegram(tarefa);
            registrarEntrega(id, entregue);
        } finally {
            enviosEmCurso.remove(id);
        }
    }

    private boolean enviarAoTelegram(TarefaTelegramEntity tarefa) {
        try {
            sender.sendMessage(tarefa.getChatId(), tarefa.getResposta());
            return true;
        } catch (RuntimeException exception) {
            log.warn("Resposta pendente para tarefa {}: {}", tarefa.getId(), exception.getClass().getSimpleName());
            return false;
        }
    }

    private void registrarEntrega(Long id, boolean entregue) {
        tx.executeWithoutResult(status -> {
            var tarefa = tarefas.bloquear(id).orElseThrow();
            int tentativas = tarefa.getTentativasEnvio() + 1;
            long espera = Math.min(ESPERA_MAXIMA_REENVIO_SEGUNDOS, ESPERA_INICIAL_REENVIO_SEGUNDOS << tentativas);

            tarefa.setEntregue(entregue);
            tarefa.setTentativasEnvio(tentativas);
            tarefa.setProximaTentativa(LocalDateTime.now().plusSeconds(espera));
            tarefas.save(tarefa);
        });
    }

    @Override
    public String status() {
        return "Core ativo. Pedidos na fila: " + totalPendentes()
                + ". Concluídos nesta execução: " + concluidas.sum() + ". Falhas: " + falhas.sum()
                + ". Disponibilidade de Ollama/Brapi depende da última consulta; não é verificada"
                + " por este comando.";
    }

    private long totalPendentes() {
        return tarefas.countByChaveStartingWithAndEstadoNot(prefixoBot, EstadoTarefaTelegramEnum.CONCLUIDA);
    }

    @PreDestroy
    public void encerrar() {
        encerrado = true;
        workers.shutdown();
        try {
            if (!workers.awaitTermination(3, TimeUnit.SECONDS)) {
                workers.shutdownNow();
            }
        } catch (InterruptedException exception) {
            workers.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
