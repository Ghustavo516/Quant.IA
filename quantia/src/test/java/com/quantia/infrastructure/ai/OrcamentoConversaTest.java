package com.quantia.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.Message;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

class OrcamentoConversaTest {

    @Test
    void historicoDescartaRodadasInteirasPeloNumeroDeMensagensEPorTamanho() {
        var sessoes = new SessoesConversa(2, Duration.ofMinutes(30), 3, 30, Clock.systemUTC());
        var sessao = sessoes.obter("a");
        sessao.registrar("oi", "resposta anterior");
        sessao.registrar("agora", "resposta");
        assertEquals(
                List.of("agora", "resposta"),
                sessao.historico().stream().map(Message::getText).toList());
        sessao.registrar("x".repeat(31), "resposta");
        assertTrue(sessao.historico().isEmpty());
    }

    @Test
    void estadoEHistoricoExpiramJuntos() {
        var relogio = mock(Clock.class);
        when(relogio.millis()).thenReturn(0L);
        var sessoes = new SessoesConversa(2, Duration.ofMinutes(30), 12, 8000, relogio);
        var sessao = sessoes.obter("a");
        sessao.registrar("oi", "olá");
        sessao.estado().ticket("PETR4");

        when(relogio.millis()).thenReturn(Duration.ofMinutes(30).toMillis());
        var novaSessao = sessoes.obter("a");
        assertNull(novaSessao.estado().ticket());
        assertTrue(novaSessao.historico().isEmpty());
    }

    @Test
    void novaSessaoRemoveAConversaMenosRecente() {
        var sessoes = new SessoesConversa(2, Duration.ofMinutes(30), 12, 8000, Clock.systemUTC());
        sessoes.obter("a").estado().ticket("PETR4");
        sessoes.obter("b").estado().ticket("VALE3");
        assertEquals("PETR4", sessoes.obter("a").estado().ticket());
        assertNull(sessoes.obter("c").estado().ticket());
        assertEquals("PETR4", sessoes.obter("a").estado().ticket());
        assertNull(sessoes.obter("b").estado().ticket());
    }
}
