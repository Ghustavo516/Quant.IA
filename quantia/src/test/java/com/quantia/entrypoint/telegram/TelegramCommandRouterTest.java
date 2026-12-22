package com.quantia.entrypoint.telegram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import com.quantia.entrypoint.telegram.handler.TelegramCommandHandler;

import org.junit.jupiter.api.Test;

import java.util.List;

class TelegramCommandRouterTest {

    @Test
    void comandoComNomeDoBotMantemArgumentosEUsuario() {
        var handler = mock(TelegramCommandHandler.class);
        when(handler.command()).thenReturn("/start");
        when(handler.execute("codigo inicial", 12L, 34L)).thenReturn("iniciado");
        var router = new TelegramCommandRouter(List.of(handler));

        assertEquals("iniciado", router.execute("/START@QuantiaBot codigo inicial", 12L, 34L));
        verify(handler).execute("codigo inicial", 12L, 34L);
    }
}
