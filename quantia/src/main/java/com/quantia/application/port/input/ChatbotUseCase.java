package com.quantia.application.port.input;

/** Contrato de entrada para processar mensagens do usuário. */
public interface ChatbotUseCase {

    String execute(Long userId, Long chatId, String message);
}
