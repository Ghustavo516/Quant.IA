package com.quantia.infrastructure.config;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class TelegramBotConfig {

    @Bean
    public TelegramBot telegramBot(@Value("${telegram.secret}") String token) {

        TelegramBot bot = new TelegramBot.Builder(token)
                .updateListenerSleep(1000)
                .build();

        var response = bot.execute(new SetMyCommands(
                new BotCommand("start", "Conversar com a Quant.IA"),
                new BotCommand("status", "Consultar status"),
                new BotCommand("ajuda", "Ver exemplos de uso")
        ));

        if (!response.isOk()) {
            throw new IllegalStateException(
                    "Erro ao registrar comandos no Telegram: " + response.description());
        }
        return bot;
    }
}
