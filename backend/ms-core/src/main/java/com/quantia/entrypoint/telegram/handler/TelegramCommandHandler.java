package com.quantia.entrypoint.telegram.handler;

public interface TelegramCommandHandler {

    String command();

    String execute(String arguments, Long userId, Long chatId);
}
