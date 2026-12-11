package com.quantia.entrypoint.telegram.handler;

import com.quantia.infrastructure.tasks.FilaTelegram;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Handlers as funcionalidadse exibidas no bot ao utilizar carcter /
 */

@Component
public class StatusCommandHandler implements TelegramCommandHandler {

    @Autowired(required = false)
    private ObjectProvider<FilaTelegram> filas;

    @Override
    public String command() {
        return "/status";
    }

    @Override
    public String execute(String arguments, Long userId, Long chatId) {
        FilaTelegram fila = filas == null ? null : filas.getIfAvailable();
        return fila == null ? "Core ativo. Telegram desabilitado nesta execução." : fila.status();
    }
}
