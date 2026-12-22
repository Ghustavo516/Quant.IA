package com.quantia.infrastructure.config;

import com.pengrad.telegrambot.TelegramBot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class TelegramBotConfig {

    @Bean
    public TelegramBot telegramBot(@Value("${telegram.secret}") String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Configure TELEGRAM_TOKEN para habilitar o bot");
        }
        return new TelegramBot.Builder(token)
                .updateListenerSleep(1000)
                .build();
    }
}
