package com.quantia.application.usecase;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.AiConversationPort;
import org.springframework.stereotype.Service;

/** Responsavel por orquestrar o processamento da conversa */

@Service
public class ChatbotUseCaseImpl implements ChatbotUseCase {

    private final AiConversationPort aiConversationPort;

    public ChatbotUseCaseImpl(AiConversationPort aiConversationPort) {
        this.aiConversationPort = aiConversationPort;
    }

    @Override
    public String execute(Long userId, Long chatId, String message) {
        return aiConversationPort.conversation(userId, chatId, message);
    }
}
