package com.quantia.application.usecase;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;

/** Orquestra a identificação do usuário e o processamento da conversa. */
@Service
public class ChatbotUseCaseImpl implements ChatbotUseCase {

    private static final Set<String> SAUDACOES =
            Set.of("oi", "olá", "ola", "e aí", "e ai", "bom dia", "boa tarde", "boa noite");

    private final AiConversationPort aiConversationPort;
    private final UsuarioTelegramUseCase usuarioTelegram;

    public ChatbotUseCaseImpl(
            AiConversationPort aiConversationPort, UsuarioTelegramUseCase usuarioTelegram) {
        this.aiConversationPort = aiConversationPort;
        this.usuarioTelegram = usuarioTelegram;
    }

    @Override
    public String execute(Long userId, Long chatId, String message) {
        Long usuarioId = usuarioTelegram.obterOuCriar(userId, chatId).getIdUsuario();

        if (message != null
                && SAUDACOES.contains(
                        message.strip()
                                .toLowerCase(Locale.ROOT)
                                .replaceAll("[.!?]+$", "")
                                .strip())) {
            return "Olá! Posso ajudar com carteiras, cotações e alertas. Envie /ajuda para ver"
                    + " exemplos.";
        }
        return aiConversationPort.conversation(usuarioId, chatId, message);
    }
}
