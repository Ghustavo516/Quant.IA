package com.quantia.infrastructure.notifications;

import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.infrastructure.database.enums.StatusNotificacaoEnum;
import com.quantia.infrastructure.database.repository.NotificacaoAlertaRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;

/** Envio externo fora de transações de banco, com reserva temporária recuperável após queda. */
@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class DespachanteNotificacoes {

    private static final Logger log = LoggerFactory.getLogger(DespachanteNotificacoes.class);

    private final NotificacaoAlertaRepository repository;

    private final MessageSenderPort sender;

    private final TransactionTemplate transacao;

    private final int maxTentativas;

    public DespachanteNotificacoes(
            NotificacaoAlertaRepository repository,
            MessageSenderPort sender,
            PlatformTransactionManager manager,
            @Value("${quantia.notificacoes.max-tentativas:5}") int maxTentativas) {
        if (maxTentativas < 1 || maxTentativas > 20) {
            throw new IllegalArgumentException("Limite de tentativas inválido");
        }
        this.repository = repository;
        this.sender = sender;
        this.maxTentativas = maxTentativas;
        this.transacao = new TransactionTemplate(manager);
        this.transacao.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.transacao.setTimeout(10);
    }

    @Scheduled(
            fixedDelayString = "${quantia.notificacoes.intervalo-ms:5000}",
            initialDelayString = "${quantia.notificacoes.intervalo-ms:5000}")
    public void enviarPendentes() {
        for (Long id :
                repository.buscarDisponiveis(
                        LocalDateTime.now(),
                        List.of(StatusNotificacaoEnum.PENDENTE, StatusNotificacaoEnum.EM_ENVIO),
                        PageRequest.of(0, 20))) {
            try {
                enviar(id);
            } catch (RuntimeException exception) {
                log.warn(
                        "Falha ao despachar notificação {}: {}",
                        id,
                        exception.getClass().getSimpleName());
            }
        }
    }

    void enviar(Long id) {
        Envio envio = transacao.execute(status -> reservar(id));
        if (envio == null) {
            return;
        }
        try {
            sender.sendMessage(envio.chatId(), envio.mensagem());
        } catch (RuntimeException exception) {
            transacao.executeWithoutResult(
                    status -> concluir(envio, exception.getClass().getSimpleName()));
            return;
        }
        transacao.executeWithoutResult(status -> concluir(envio, null));
    }

    private Envio reservar(Long id) {
        var registro = repository.bloquear(id).orElse(null);
        var agora = LocalDateTime.now();
        if (registro == null
                || (registro.getStatus() != StatusNotificacaoEnum.PENDENTE
                        && registro.getStatus() != StatusNotificacaoEnum.EM_ENVIO)
                || registro.getDisponivelEm().isAfter(agora)) {
            return null;
        }
        if (registro.getTentativas() >= maxTentativas) {
            registro.setStatus(StatusNotificacaoEnum.FALHOU);
            repository.save(registro);
            return null;
        }
        registro.setTentativas(registro.getTentativas() + 1);
        registro.setStatus(StatusNotificacaoEnum.EM_ENVIO);
        registro.setDisponivelEm(agora.plusMinutes(2));
        repository.save(registro);
        return new Envio(
                id, registro.getChatId(), registro.getMensagem(), registro.getTentativas());
    }

    private void concluir(Envio envio, String falha) {
        var registro = repository.bloquear(envio.id()).orElse(null);
        if (registro == null
                || registro.getStatus() != StatusNotificacaoEnum.EM_ENVIO
                || registro.getTentativas() != envio.tentativa()) {
            return;
        }
        registro.setUltimaFalha(falha);
        if (falha == null) {
            registro.setStatus(StatusNotificacaoEnum.ENVIADA);
            registro.setEnviadaEm(LocalDateTime.now());
        } else {
            registro.setStatus(
                    registro.getTentativas() >= maxTentativas
                            ? StatusNotificacaoEnum.FALHOU
                            : StatusNotificacaoEnum.PENDENTE);
            registro.setDisponivelEm(
                    LocalDateTime.now()
                            .plusSeconds(
                                    Math.min(900, 5L << Math.min(8, registro.getTentativas()))));
        }
        repository.save(registro);
    }

    private record Envio(Long id, Long chatId, String mensagem, int tentativa) {}
}
