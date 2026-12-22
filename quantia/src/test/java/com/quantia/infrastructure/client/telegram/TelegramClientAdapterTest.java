package com.quantia.infrastructure.client.telegram;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

class TelegramClientAdapterTest {
    @Test
    void divideRespostaLongaSemQuebrarEmoji() {
        var bot = mock(TelegramBot.class);
        var resposta = mock(SendResponse.class);
        when(resposta.isOk()).thenReturn(true);
        var partes = new ArrayList<String>();
        when(bot.execute(any(SendMessage.class)))
                .thenAnswer(
                        invocacao -> {
                            SendMessage pedido = invocacao.getArgument(0);
                            partes.add((String) pedido.getParameters().get("text"));
                            return resposta;
                        });
        String texto = "a".repeat(3499) + "😀" + "b".repeat(4000);
        new TelegramClientAdapter(bot).sendMessage(1L, texto);
        assertEquals(texto, String.join("", partes));
        assertEquals(3, partes.size());
        assertTrue(
                partes.stream()
                        .allMatch(
                                p ->
                                        p.length() <= 3500
                                                && !Character.isHighSurrogate(
                                                        p.charAt(p.length() - 1))));
    }

    @Test
    void interrompeEnvioQuandoTelegramRejeita() {
        var bot = mock(TelegramBot.class);
        var resposta = mock(SendResponse.class);
        when(bot.execute(any(SendMessage.class))).thenReturn(resposta);
        assertThrows(
                IllegalStateException.class,
                () -> new TelegramClientAdapter(bot).sendMessage(1L, "a".repeat(8000)));
        verify(bot, times(1)).execute(any(SendMessage.class));
    }
}
