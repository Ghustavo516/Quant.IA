package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**Responsavel por direcionar, se deve comunicar com o modelo (LLM) ou executar um caso de uso,
 * com isso passando a mensagem, contexto e a identidade do usuario*/

@Component
public class SpringAiConversationAdapter implements AiConversationPort {

    private final ChatClient chatClient;
    public SpringAiConversationAdapter(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String conversation(Long usuarioId, Long chatId, String message) {

        //Atua como referencia de memoria
        String conversationId = String.format("telegram:%s:%s", chatId, usuarioId);
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId
                ))
                .toolContext(Map.of(
                        "usuarioId", usuarioId,
                        "conversationId", conversationId
                ))
                .call()
                .content();
    }
}
