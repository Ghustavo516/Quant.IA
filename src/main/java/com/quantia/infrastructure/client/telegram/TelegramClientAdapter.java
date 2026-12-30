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
        if (message == null || message.isBlank())
            return;
        for (int inicio = 0; inicio < message.length();) {
            int fim = Math.min(inicio + 3500, message.length());
            if (fim < message.length() && Character.isHighSurrogate(message.charAt(fim - 1)))
                fim--;
            SendResponse response = telegramBot.execute(new SendMessage(chatId, message.substring(inicio, fim)));
            if (response == null || !response.isOk()) {
                throw new IllegalStateException("Não foi possível entregar a mensagem ao Telegram");
            }

            inicio = fim;
        }
    }
}
