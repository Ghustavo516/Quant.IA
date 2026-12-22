package com.quantia.application.port.input;

/**Contrato de entrada para processar messagem do usuario*/

public interface ChatbotUseCase {

    String execute(Long userId, Long chatId, String message);
}
