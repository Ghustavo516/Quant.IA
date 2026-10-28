package com.quantia.entrypoint.telegram.handler;

import org.springframework.stereotype.Component;

@Component
public class StartCommandHandler implements TelegramCommandHandler {

    @Override
    public String command() {
        return "/start";
    }

    @Override
    public String execute(String arguments, Long userId) {
        return "Bem-vindo ao Quantia! Como posso ajudar?";
    }
}
