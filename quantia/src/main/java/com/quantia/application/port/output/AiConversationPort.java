package com.quantia.application.port.output;

/** Contrato de saida, permite que aplicação solicitar uma resposta a IA */
public interface AiConversationPort {

    String conversation(Long userId, Long chatId, String message);
}
