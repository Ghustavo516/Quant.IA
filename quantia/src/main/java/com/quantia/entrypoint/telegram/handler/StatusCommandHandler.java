package com.quantia.entrypoint.telegram.handler;

import com.quantia.application.port.output.FilaMensagensPort;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class StatusCommandHandler implements TelegramCommandHandler {
    private final ObjectProvider<FilaMensagensPort> filas;

    public StatusCommandHandler(ObjectProvider<FilaMensagensPort> filas) {
        this.filas = filas;
    }

    @Override
    public String command() {
        return "/status";
    }

    @Override
    public String execute(String arguments, Long userId, Long chatId) {
        FilaMensagensPort fila = filas.getIfAvailable();
        return fila == null ? "Core ativo. Telegram desabilitado nesta execução." : fila.status();
    }
}
