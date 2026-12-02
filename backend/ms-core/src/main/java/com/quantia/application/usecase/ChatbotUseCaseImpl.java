package com.quantia.application.usecase;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.usuario.UsuarioUseCase;
import org.springframework.stereotype.Service;

/** Responsavel por orquestrar o processamento da conversa */

@Service
public class ChatbotUseCaseImpl implements ChatbotUseCase {

    private final AiConversationPort aiConversationPort;
    private final UsuarioUseCase usuarioTelegram;

    public ChatbotUseCaseImpl(AiConversationPort aiConversationPort, UsuarioUseCase usuarioTelegram) {
        this.aiConversationPort = aiConversationPort;
        this.usuarioTelegram = usuarioTelegram;
    }

    @Override
    public String execute(Long userId, Long chatId, String message) {
        Long usuarioId = usuarioTelegram.obterOuCriar(userId, chatId).getIdUsuario();
        return aiConversationPort.conversation(usuarioId, chatId, message);
    }
}
