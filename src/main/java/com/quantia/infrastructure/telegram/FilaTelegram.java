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

    private static final int MAX_TENTATIVAS_ENVIO = 5;
    private static final PageRequest PRIMEIRA_TAREFA = PageRequest.of(0, 1);
    private static final PageRequest LOTE_RESPOSTAS = PageRequest.of(0, 20);

    private final TarefaTelegramRepository tarefas;

    private final OperacoesIdempotentes operacoes;

    private final ComandoTelegramPort router;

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
                        ComandoTelegramPort router,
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
        this.router = router;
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
        tx.executeWithoutResult(s -> tarefas.recuperarInterrompidas(rapida, prefixoBot + "%",
            EstadoTarefaTelegramEnum.PENDENTE, EstadoTarefaTelegramEnum.EXECUTANDO));
    }

    /** Só confirma ao Telegram mensagens que já estão no banco. */
    @Override
    public synchronized boolean receber(Integer updateId, Long usuario, Long chat, String mensagem) {
        if (encerrado || updateId == null
                || usuario == null || chat == null
                || mensagem == null || mensagem.length() > 16000) {
            return false;
        }

        String chave = prefixoBot + updateId;
        if (tarefas.existsByChave(chave)) {
            return true;
        }
        if (totalPendentes() >= capacidade) {
            return false;
        }

        var tarefa = new TarefaTelegramEntity();
        tarefa.setChave(chave);
        tarefa.setUsuarioTelegram(usuario);
        tarefa.setChatId(chat);
        tarefa.setMensagem(mensagem);
        tarefa.setRapida(mensagem.startsWith("/"));
        tarefa.setEstado(EstadoTarefaTelegramEnum.PENDENTE);
        var agora = LocalDateTime.now();
        tarefa.setCriadaEm(agora);
        tarefa.setProximaTentativa(agora);
        try {
            tx.executeWithoutResult(s -> tarefas.saveAndFlush(tarefa));
        } catch (DataIntegrityViolationException exception) {
            if (!tarefas.existsByChave(chave)) {
                throw exception;
            }
        }
        despachar();
        return true;
    }

    @Scheduled(fixedDelayString = "${quantia.telegram.recuperacao-ms:5000}")
    public void despachar() {
        if (encerrado) {
            return;
        }

        iniciar(false);
        iniciar(true);
    }

    private void iniciar(boolean rapida) {
        AtomicBoolean ocupado = rapida ? rapidoOcupado : normalOcupado;
        if (encerrado || !ocupado.compareAndSet(false, true)) {
            return;
        }

        try {
            workers.execute(() -> processar(rapida, ocupado));
        } catch (RejectedExecutionException exception) {
            ocupado.set(false);
        }
    }

    private void processar(boolean rapida, AtomicBoolean ocupado) {
        try {
            try {
                recuperar(rapida);
                processarPendentes(rapida);
                if (!rapida && !encerrado) {
                    reenviar();
                }
            } finally {
                ocupado.set(false);
            }

            // Uma mensagem pode ter chegado depois da última consulta da fila.
            if (!encerrado && !proximas(rapida).isEmpty()) {
                iniciar(rapida);
            }
        } catch (RuntimeException exception) {
            log.warn("Falha no processamento da fila: {}", exception.getClass().getSimpleName());
        }
    }

    private void processarPendentes(boolean rapida) {
        while (!encerrado) {
            var ids = proximas(rapida);
            if (ids.isEmpty()) {
                return;
            }

            var tarefa = reservar(ids.getFirst());
            if (tarefa != null) {
                executar(tarefa);
                iniciar(!rapida);
            }
        }
    }

    private List<Long> proximas(boolean rapida) {
        return tarefas.proximas(prefixoBot + "%", rapida, EstadoTarefaTelegramEnum.PENDENTE,
            EstadoTarefaTelegramEnum.CONCLUIDA, PRIMEIRA_TAREFA);
    }

    private TarefaTelegramEntity reservar(Long id) {
        return tx.execute(s -> tarefas.bloquear(id)
                .filter(tarefa -> tarefa.getEstado() == EstadoTarefaTelegramEnum.PENDENTE)
                .map(tarefa -> {
                    tarefa.setEstado(EstadoTarefaTelegramEnum.EXECUTANDO);
                    return tarefa;
                }).orElse(null));
    }

    private void executar(TarefaTelegramEntity tarefa) {
        long inicio = System.nanoTime();
        String resposta;
        ContextoExecucao.definir(tarefa.getChave());
        try {
            var anteriores = operacoes.resultados(tarefa.getChave());
            if (!anteriores.isEmpty()) {
                // Não pedir ao modelo que planeje novamente uma tarefa parcialmente confirmada.
                resposta = String.join("\n", anteriores) + "\n"
                        + "Recuperei os resultados registrados. Se faltou alguma etapa,"
                        + " informe o que deseja concluir.";
            } else {
                resposta = tarefa.getMensagem().startsWith("/")
                    ? router.execute(tarefa.getMensagem(), tarefa.getUsuarioTelegram(), tarefa.getChatId())
                    : chatbot.execute(tarefa.getUsuarioTelegram(), tarefa.getChatId(), tarefa.getMensagem());
            }
        } catch (RuntimeException exception) {
            falhas.increment();
            var resultados = operacoes.resultados(tarefa.getChave());
            resposta = resultados.isEmpty() ? "Não foi possível concluir seu pedido agora. Tente novamente."
                : String.join("\n", resultados) + "\n" + "As etapas acima foram registradas; não consegui concluir o"
                        + " restante do pedido.";
            log.warn("Falha na tarefa {}: {}", tarefa.getId(), exception.getClass().getSimpleName());
        } finally {
            ContextoExecucao.limpar();
        }
        final String texto = resposta == null ? "Não obtive uma resposta. Pode tentar novamente?" : resposta;
        tx.executeWithoutResult(s -> {
            var atual = tarefas.bloquear(tarefa.getId()).orElseThrow();
            atual.setResposta(texto);
            atual.setEstado(EstadoTarefaTelegramEnum.CONCLUIDA);
            atual.setProximaTentativa(LocalDateTime.now());
            tarefas.save(atual);
        });
        concluidas.increment();
        log.info("tarefa_concluida id={} duracao_ms={} via={}", tarefa.getId(),
            (System.nanoTime() - inicio) / 1_000_000, tarefa.isRapida() ? "rapida" : "normal");
        entregar(tarefa.getId());
    }

    private void reenviar() {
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
            entregarInterno(id);
        } finally {
            enviosEmCurso.remove(id);
        }
    }

    private void entregarInterno(Long id) {
        var tarefa = tarefas.findById(id).orElseThrow();
        if (tarefa.isEntregue()
                || tarefa.getTentativasEnvio() >= MAX_TENTATIVAS_ENVIO
                || tarefa.getProximaTentativa().isAfter(LocalDateTime.now())) {
            return;
        }

        boolean entregue = false;
        try {
            sender.sendMessage(tarefa.getChatId(), tarefa.getResposta());
            entregue = true;
        } catch (RuntimeException exception) {
            log.warn("Resposta pendente para tarefa {}: {}", id, exception.getClass().getSimpleName());
        }
        boolean sucesso = entregue;
        tx.executeWithoutResult(s -> {
            var atual = tarefas.bloquear(id).orElseThrow();
            atual.setEntregue(sucesso);
            atual.setTentativasEnvio(atual.getTentativasEnvio() + 1);
            atual.setProximaTentativa(LocalDateTime.now().plusSeconds(Math.min(300, 5L << atual.getTentativasEnvio())));
            tarefas.save(atual);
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
