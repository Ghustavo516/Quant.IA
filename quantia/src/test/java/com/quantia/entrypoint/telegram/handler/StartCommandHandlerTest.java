package com.quantia.entrypoint.telegram.handler;

import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StartCommandHandlerTest {
    @Test
    void inicioRegistraUsuarioSemPedirVinculo() {
        var usuarios = mock(UsuarioTelegramUseCase.class);
        String resposta = new StartCommandHandler(usuarios).execute("", 20L, 30L);
        verify(usuarios).obterOuCriar(20L, 30L);
        assertTrue(resposta.contains("investimentos"));
        assertFalse(resposta.contains("código"));
    }
}
