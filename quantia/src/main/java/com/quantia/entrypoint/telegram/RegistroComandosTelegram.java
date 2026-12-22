package com.quantia.entrypoint.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Registrar o menu é dispensável para receber mensagens e não deve impedir a inicialização. */
@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class RegistroComandosTelegram {

    private static final Logger log = LoggerFactory.getLogger(RegistroComandosTelegram.class);

    private final TelegramBot bot;

    private boolean registrado;

    private int tentativas;

    public RegistroComandosTelegram(TelegramBot bot) {
        this.bot = bot;
    }

    @Scheduled(initialDelay = 1000, fixedDelay = 60000)
    public void registrar() {
        if (registrado || tentativas >= 3) {
            return;
        }
        tentativas++;
        try {
            var resposta =
                    bot.execute(
                            new SetMyCommands(
                                    new BotCommand("start", "Conversar com a Quant.IA"),
                                    new BotCommand("status", "Consultar status"),
                                    new BotCommand("ajuda", "Ver exemplos de uso")));
            registrado = resposta != null && resposta.isOk();
            if (!registrado) {
                log.warn(
                        "Não foi possível registrar o menu do bot. Tentativa {} de 3.", tentativas);
            }
        } catch (RuntimeException exception) {
            log.warn(
                    "Falha temporária no registro do menu: {}",
                    exception.getClass().getSimpleName());
        }
    }
}
