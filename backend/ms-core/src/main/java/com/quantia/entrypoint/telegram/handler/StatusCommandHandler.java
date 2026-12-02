package com.quantia.entrypoint.telegram.handler;

import org.springframework.stereotype.Component;

@Component
public class StatusCommandHandler implements TelegramCommandHandler{

    @Override
    public String command() {
        return "/status";
    }

    @Override
    public String execute(String arguments, Long userId, Long chatId) {
        return "Quantia está funcionando normalmente!";
    }
}
