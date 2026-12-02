package com.quantia.entrypoint.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Update;
import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.MessageSenderPort;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**Responsavel por receber as mensagens do telegram*/
@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class TelegramUpdateListener {

    private static final Logger log = LoggerFactory.getLogger(TelegramUpdateListener.class);

    private final TelegramBot telegramBot;
    private final TelegramCommandRouter router;
    private final MessageSenderPort port;
    private final ChatbotUseCase chatbotUseCase;

    public TelegramUpdateListener(TelegramBot telegramBot, TelegramCommandRouter router,
                                  MessageSenderPort port, ChatbotUseCase chatbotUseCase) {
        this.telegramBot = telegramBot;
        this.router = router;
        this.port = port;
        this.chatbotUseCase = chatbotUseCase;
    }

    @PostConstruct
    public void start() {
        telegramBot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                processUpdate(update);
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        }, exception -> {
            System.err.println("Erro ao receber mensagens do Telegram: " + exception.getMessage());
        });
    }

    void processUpdate(Update update) {
        if (update.message() == null || update.message().text() == null || update.message().from() == null
                || update.message().chat() == null) {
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
        telegramBot.removeGetUpdatesListener();
    }
}
