package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SpringAiConversationAdapter implements AiConversationPort {

    private final ChatClient chatClient;

    public SpringAiConversationAdapter(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String conversation(Long usuarioId, Long chatId, String message) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new IllegalArgumentException("Usuário não identificado");
        }
        String conversationId = "telegram:" + chatId + ":usuario:" + usuarioId;
        return chatClient.prompt().user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .toolContext(Map.of("usuarioId", usuarioId, "conversationId", conversationId))
                .call().content();
    }

}
