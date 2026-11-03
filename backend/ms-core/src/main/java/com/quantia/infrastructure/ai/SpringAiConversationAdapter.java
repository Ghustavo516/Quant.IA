package com.quantia.infrastructure.ai;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.infrastructure.ai.approval.PendingOperationService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**Responsavel por direcionar, se deve comunicar com o modelo (LLM) ou executar um caso de uso,
 * com isso passando a mensagem, contexto e a identidade do usuario*/

@Component
public class SpringAiConversationAdapter implements AiConversationPort {

    private final ChatClient chatClient;
    private final PendingOperationService pendingOperationService;

    public SpringAiConversationAdapter(ChatClient chatClient,
                                       PendingOperationService pendingOperationService) {
        this.chatClient = chatClient;
        this.pendingOperationService = pendingOperationService;
    }

    public String conversation(Long telegramUserId, Long chatId, String message){

        //Atua como referencia de memoria
        String conversationId = String.format("telegram:%s:%s", chatId, telegramUserId);
        var approvalResponse = pendingOperationService.handleUserResponse(conversationId, message);
        if (approvalResponse.isPresent()) {
            return approvalResponse.get();
        }

        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId
                ))
                .toolContext(Map.of(
                        "telegramUserId", telegramUserId,
                        "conversationId", conversationId
                ))
                .call()
                .content();
    }
}
