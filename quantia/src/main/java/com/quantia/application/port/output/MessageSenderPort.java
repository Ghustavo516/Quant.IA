package com.quantia.application.port.output;

public interface MessageSenderPort {

    void sendMessage(Long chatId, String message);
}
