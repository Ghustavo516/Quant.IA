package com.quantia.entrypoint.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.TelegramException;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.GetUpdates;
import com.pengrad.telegrambot.response.BaseResponse;
import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.infrastructure.tasks.FilaTelegram;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Responsavel por receber as mensagens do telegram
 */
@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class TelegramUpdateListener {

    private static final Logger log = LoggerFactory.getLogger(TelegramUpdateListener.class);

    private final CountDownLatch encerramento = new CountDownLatch(1);

    private long esperaReconexao = 1;

    private final TelegramBot telegramBot;

    private final TelegramCommandRouter router;

    private final MessageSenderPort port;

    private final ChatbotUseCase chatbotUseCase;

    private FilaTelegram fila;

    @Autowired
    public void configurarFila(FilaTelegram fila) {
        this.fila = fila;
    }

    public TelegramUpdateListener(TelegramBot telegramBot, TelegramCommandRouter router,
                                  MessageSenderPort port, ChatbotUseCase chatbotUseCase) {
        this.telegramBot = telegramBot;
        this.router = router;
        this.port = port;
        this.chatbotUseCase = chatbotUseCase;
    }

    @PostConstruct
    public void start() {
        GetUpdates request = new GetUpdates().timeout(30).limit(50).allowedUpdates("message");
        telegramBot.setUpdatesListener(this::processUpdates, this::tratarFalha, request);
    }

    void tratarFalha(TelegramException exception) {
        BaseResponse response = exception.response();
        if (response != null && (response.errorCode() == 401 || response.errorCode() == 404)) {
            log.error("Telegram recusou o acesso ao bot. Verifique o token configurado e reinicie o core.");
            stop();
            return;
        }
        if (response != null && response.errorCode() == 409) {
            log.error("Conflito no recebimento do Telegram. Mantenha apenas uma instância do bot e verifique se existe webhook ativo.");
            stop();
            return;
        }

        long espera = calcularEspera(exception);
        if (response != null) {
            log.warn("Telegram retornou HTTP {}. Nova tentativa em {} segundo(s).", response.errorCode(), espera);
        } else {
            log.warn("Falha de conexão com o Telegram. Nova tentativa em {} segundo(s).", espera);
        }
        aguardar(espera);
    }

    long calcularEspera(TelegramException exception) {
        esperaReconexao = Math.min(30, esperaReconexao * 2);
        BaseResponse response = exception.response();
        if (response != null && response.parameters() != null && response.parameters().retryAfter() != null
                && response.parameters().retryAfter() > 0) {
            return response.parameters().retryAfter();
        }
        return esperaReconexao;
    }

    void aguardar(long segundos) {
        try {
            encerramento.await(segundos, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            stop();
        }
    }

    int processUpdates(List<Update> updates) {
        esperaReconexao = 1;
        int ultimoConfirmado = UpdatesListener.CONFIRMED_UPDATES_NONE;
        for (Update update : updates) {
            try {
                if (fila != null && update != null && update.message() != null
                        && update.message().text() != null && update.message().from() != null
                        && update.message().chat() != null && update.message().chat().type() == Chat.Type.Private) {
                    if (!fila.receber(update.updateId(), update.message().from().id(), update.message().chat().id(), update.message().text())) {
                        return ultimoConfirmado;
                    }
                } else {
                    processUpdate(update);
                }
                if (update != null) {
                    ultimoConfirmado = update.updateId();
                }
            } catch (RuntimeException exception) {
                if (fila != null) {
                    log.warn("Atualização não confirmada por falha na fila: {}", exception.getClass().getSimpleName());
                    return ultimoConfirmado;
                }
                // Não repetir operações financeiras de um lote por falha no envio da resposta.
                log.warn("Falha ao processar ou responder uma atualização: {}", exception.getClass().getSimpleName());
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    void processUpdate(Update update) {
        if (update == null || update.message() == null || update.message().text() == null
                || update.message().from() == null || update.message().chat() == null) {
            return;
        }

        Long chatId = update.message().chat().id();
        if (update.message().chat().type() != Chat.Type.Private) {
            port.sendMessage(chatId, "Por segurança, fale comigo em uma conversa privada.");
            return;
        }
        Long telegramUserId = update.message().from().id();
        String message = update.message().text();

        String response;
        try {
            if (message.startsWith("/")) {
                response = router.execute(message, telegramUserId, chatId);
            } else {
                response = chatbotUseCase.execute(telegramUserId, chatId, message);
            }
        } catch (RuntimeException exception) {
            log.warn("Falha ao processar mensagem do Telegram: {}", exception.getClass().getSimpleName());
            response = "Não foi possível processar sua mensagem agora. Tente novamente.";
        }

        if (response != null && !response.isBlank()) {
            port.sendMessage(chatId, response);
        }
    }

    @PreDestroy
    public void stop() {
        encerramento.countDown();
        telegramBot.removeGetUpdatesListener();
    }
}
