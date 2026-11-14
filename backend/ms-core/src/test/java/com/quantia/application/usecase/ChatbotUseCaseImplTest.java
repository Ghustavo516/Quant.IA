package com.quantia.application.usecase;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.usuario.TelegramVinculoUseCase;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatbotUseCaseImplTest {

    private final AiConversationPort ai = mock(AiConversationPort.class);
    private final TelegramVinculoUseCase vinculo = mock(TelegramVinculoUseCase.class);
    private final ChatbotUseCaseImpl chatbot = new ChatbotUseCaseImpl(ai, vinculo);

    @Test
    void usaIdentidadeVinculadaParaAConsultaDaIa() {
        when(vinculo.buscarUsuario(200L)).thenReturn(Optional.of(10L));
        when(ai.conversation(10L, 300L, "minhas carteiras")).thenReturn("carteira");
        assertEquals("carteira", chatbot.execute(200L, 300L, "minhas carteiras"));
        verify(ai).conversation(10L, 300L, "minhas carteiras");
    }

    @Test
    void naoChamaIaQuandoTelegramNaoEstaVinculado() {
        assertTrue(chatbot.execute(200L, 300L, "minhas carteiras").contains("Vincule"));
        verifyNoInteractions(ai);
    }
}
