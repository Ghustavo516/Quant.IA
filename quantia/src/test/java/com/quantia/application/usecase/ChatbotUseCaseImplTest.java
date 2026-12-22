package com.quantia.application.usecase;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.domain.model.UsuarioDomain;

import org.junit.jupiter.api.Test;

class ChatbotUseCaseImplTest {
    @Test
    void conversaUsaUsuarioCriadoPeloTelegram() {
        var ai = mock(AiConversationPort.class);
        var usuarios = mock(UsuarioTelegramUseCase.class);
        var usuario = new UsuarioDomain();
        usuario.setIdUsuario(10L);
        when(usuarios.obterOuCriar(200L, 300L)).thenReturn(usuario);
        when(ai.conversation(10L, 300L, "minhas carteiras")).thenReturn("carteira");
        assertEquals(
                "carteira",
                new ChatbotUseCaseImpl(ai, usuarios).execute(200L, 300L, "minhas carteiras"));
        verify(ai).conversation(10L, 300L, "minhas carteiras");
    }
}
