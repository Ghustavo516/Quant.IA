package com.quantia.application.usecase;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.usuario.TelegramVinculoUseCase;
import org.springframework.stereotype.Service;

/** Responsavel por orquestrar o processamento da conversa */

@Service
public class ChatbotUseCaseImpl implements ChatbotUseCase {

    private final AiConversationPort aiConversationPort;
    private final TelegramVinculoUseCase vinculoUseCase;

    public ChatbotUseCaseImpl(AiConversationPort aiConversationPort, TelegramVinculoUseCase vinculoUseCase) {
        this.aiConversationPort = aiConversationPort;
        this.vinculoUseCase = vinculoUseCase;
    }

    @Override
    public String execute(Long userId, Long chatId, String message) {
        return vinculoUseCase.buscarUsuario(userId)
                .map(usuarioId -> aiConversationPort.conversation(usuarioId, chatId, message))
                .orElse("Vincule sua conta antes de consultar suas carteiras. Envie /start para receber instruções.");
    }
}
