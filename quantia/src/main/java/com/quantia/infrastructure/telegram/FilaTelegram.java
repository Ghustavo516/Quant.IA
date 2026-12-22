package com.quantia.infrastructure.telegram;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.FilaMensagensPort;
import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.entrypoint.telegram.TelegramCommandRouter;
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
 * Inbox durável. Uma inferência por vez, com uma via adicional para comandos e consultas
 * explícitas.
 */
@Service
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class FilaTelegram implements FilaMensagensPort {

    private static final Logger log = LoggerFactory.getLogger(FilaTelegram.class);

    private final TarefaTelegramRepository tarefas;

    private final OperacoesIdempotentes operacoes;

    private final TelegramCommandRouter router;

    private final ChatbotUseCase chatbot;

    private final MessageSenderPort sender;

    private final TransactionTemplate tx;

    private final int capacidade;

    private final String botId;

    private final Set<Long> enviosEmCurso = ConcurrentHashMap.newKeySet();

    private final ExecutorService workers = Executors.newFixedThreadPool(2);

    private final AtomicBoolean normalOcupado = new AtomicBoolean();

    private final AtomicBoolean rapidoOcupado = new AtomicBoolean();

    private volatile boolean encerrado;

    private final LongAdder concluidas = new LongAdder();

    private final LongAdder falhas = new LongAdder();

    public FilaTelegram(
            TarefaTelegramRepository tarefas,
            OperacoesIdempotentes operacoes,
            TelegramCommandRouter router,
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
        this.botId = token.split(":", 2)[0];
    }

    @PostConstruct
    public void recuperar() {
        tx.executeWithoutResult(
                s ->
                        tarefas.recuperarInterrompidas(
                                null,
                                botId + ":%",
                                EstadoTarefaTelegramEnum.PENDENTE,
                                EstadoTarefaTelegramEnum.EXECUTANDO));
    }

    /** Só confirma ao Telegram mensagens que já estão no banco. */
    @Override
    public synchronized boolean receber(
            Integer updateId, Long usuario, Long chat, String mensagem) {
        if (encerrado
                || updateId == null
                || usuario == null
                || chat == null
                || mensagem == null
                || mensagem.length() > 16000) {
            return false;
        }
        String chave = botId + ":" + updateId;
        if (tarefas.existsByChave(chave)) {
            return true;
        }
        if (tarefas.countByChaveStartingWithAndEstadoNot(
                        botId + ":", EstadoTarefaTelegramEnum.CONCLUIDA)
                >= capacidade) {
            return false;
        }
        var tarefa = new TarefaTelegramEntity();
        tarefa.setChave(chave);
        tarefa.setUsuarioTelegram(usuario);
        tarefa.setChatId(chat);
        tarefa.setMensagem(mensagem);
        tarefa.setRapida(mensagem.startsWith("/"));
        tarefa.setEstado(EstadoTarefaTelegramEnum.PENDENTE);
        tarefa.setCriadaEm(LocalDateTime.now());
        tarefa.setProximaTentativa(LocalDateTime.now());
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
        iniciar(false, normalOcupado);
        iniciar(true, rapidoOcupado);
    }

    private void iniciar(boolean rapida, AtomicBoolean ocupado) {
        if (!ocupado.compareAndSet(false, true)) {
            return;
        }
        try {
            workers.submit(
                    () -> {
                        try {
                            tx.executeWithoutResult(
                                    s ->
                                            tarefas.recuperarInterrompidas(
                                                    rapida,
                                                    botId + ":%",
                                                    EstadoTarefaTelegramEnum.PENDENTE,
                                                    EstadoTarefaTelegramEnum.EXECUTANDO));
                            while (!encerrado) {
                                List<Long> ids =
                                        tarefas.proximas(
                                                botId + ":%",
                                                rapida,
                                                EstadoTarefaTelegramEnum.PENDENTE,
                                                EstadoTarefaTelegramEnum.CONCLUIDA,
                                                PageRequest.of(0, 1));
                                if (ids.isEmpty()) {
                                    break;
                                }
                                TarefaTelegramEntity tarefa =
                                        tx.execute(
                                                s -> {
                                                    var t =
                                                            tarefas.bloquear(ids.getFirst())
                                                                    .orElseThrow();
                                                    if (t.getEstado()
                                                            != EstadoTarefaTelegramEnum.PENDENTE) {
                                                        return null;
                                                    }
                                                    t.setEstado(
                                                            EstadoTarefaTelegramEnum.EXECUTANDO);
                                                    return tarefas.save(t);
                                                });
                                if (tarefa != null) {
                                    executar(tarefa);
                                    iniciar(!rapida, rapida ? normalOcupado : rapidoOcupado);
                                }
                            }
                            if (!rapida) {
                                reenviar();
                            }
                        } catch (RuntimeException exception) {
                            log.warn(
                                    "Falha no processamento da fila: {}",
                                    exception.getClass().getSimpleName());
                        } finally {
                            ocupado.set(false);
                            if (!encerrado
                                    && !tarefas.proximas(
                                                    botId + ":%",
                                                    rapida,
                                                    EstadoTarefaTelegramEnum.PENDENTE,
                                                    EstadoTarefaTelegramEnum.CONCLUIDA,
                                                    PageRequest.of(0, 1))
                                            .isEmpty()) {
                                iniciar(rapida, ocupado);
                            }
                        }
                    });
        } catch (RejectedExecutionException exception) {
            ocupado.set(false);
        }
    }

    private void executar(TarefaTelegramEntity tarefa) {
        long inicio = System.nanoTime();
        String resposta;
        ContextoExecucao.definir(tarefa.getChave());
        try {
            var anteriores = operacoes.resultados(tarefa.getChave());
            if (!anteriores.isEmpty()) {
                // Não pedir ao modelo que planeje novamente uma tarefa parcialmente confirmada.
                resposta =
                        String.join("\n", anteriores)
                                + "\n"
                                + "Recuperei os resultados registrados. Se faltou alguma etapa,"
                                + " informe o que deseja concluir.";
            } else {
                resposta =
                        tarefa.getMensagem().startsWith("/")
                                ? router.execute(
                                        tarefa.getMensagem(),
                                        tarefa.getUsuarioTelegram(),
                                        tarefa.getChatId())
                                : chatbot.execute(
                                        tarefa.getUsuarioTelegram(),
                                        tarefa.getChatId(),
                                        tarefa.getMensagem());
            }
        } catch (RuntimeException exception) {
            falhas.increment();
            var resultados = operacoes.resultados(tarefa.getChave());
            resposta =
                    resultados.isEmpty()
                            ? "Não foi possível concluir seu pedido agora. Tente novamente."
                            : String.join("\n", resultados)
                                    + "\n"
                                    + "As etapas acima foram registradas; não consegui concluir o"
                                    + " restante do pedido.";
            log.warn(
                    "Falha na tarefa {}: {}", tarefa.getId(), exception.getClass().getSimpleName());
        } finally {
            ContextoExecucao.limpar();
        }
        final String texto =
                resposta == null ? "Não obtive uma resposta. Pode tentar novamente?" : resposta;
        tx.executeWithoutResult(
                s -> {
                    var atual = tarefas.bloquear(tarefa.getId()).orElseThrow();
                    atual.setResposta(texto);
                    atual.setEstado(EstadoTarefaTelegramEnum.CONCLUIDA);
                    atual.setProximaTentativa(LocalDateTime.now());
                    tarefas.save(atual);
                });
        concluidas.increment();
        log.info(
                "tarefa_concluida id={} duracao_ms={} via={}",
                tarefa.getId(),
                (System.nanoTime() - inicio) / 1_000_000,
                tarefa.isRapida() ? "rapida" : "normal");
        entregar(tarefa.getId());
    }

    private void reenviar() {
        for (var t :
                tarefas.buscarRespostasPendentes(
                        botId + ":", EstadoTarefaTelegramEnum.CONCLUIDA, 5, LocalDateTime.now())) {
            entregar(t.getId());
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
                || tarefa.getTentativasEnvio() >= 5
                || tarefa.getProximaTentativa().isAfter(LocalDateTime.now())) {
            return;
        }
        boolean entregue = false;
        try {
            sender.sendMessage(tarefa.getChatId(), tarefa.getResposta());
            entregue = true;
        } catch (RuntimeException exception) {
            log.warn(
                    "Resposta pendente para tarefa {}: {}",
                    id,
                    exception.getClass().getSimpleName());
        }
        boolean sucesso = entregue;
        tx.executeWithoutResult(
                s -> {
                    var atual = tarefas.bloquear(id).orElseThrow();
                    atual.setEntregue(sucesso);
                    atual.setTentativasEnvio(atual.getTentativasEnvio() + 1);
                    atual.setProximaTentativa(
                            LocalDateTime.now()
                                    .plusSeconds(Math.min(300, 5L << atual.getTentativasEnvio())));
                    tarefas.save(atual);
                });
    }

    @Override
    public String status() {
        return "Core ativo. Pedidos na fila: "
                + tarefas.countByChaveStartingWithAndEstadoNot(
                        botId + ":", EstadoTarefaTelegramEnum.CONCLUIDA)
                + ". Concluídos nesta execução: "
                + concluidas.sum()
                + ". Falhas: "
                + falhas.sum()
                + ". Disponibilidade de Ollama/Brapi depende da última consulta; não é verificada"
                + " por este comando.";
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
