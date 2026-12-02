package com.quantia.infrastructure.client.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import com.quantia.application.port.output.MessageSenderPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class TelegramClientAdapter implements MessageSenderPort {

    private final TelegramBot telegramBot;

    public TelegramClientAdapter(TelegramBot telegramBot) {
        this.telegramBot = telegramBot;
    }

    @Override
    public void sendMessage(Long chatId, String message) {
        SendResponse response = telegramBot.execute(new SendMessage(chatId, message));

        if (!response.isOk()) {
            throw new IllegalStateException("Erro ao enviar mensagem para Telegram: "
                    + response.description());
        }
    }
}
