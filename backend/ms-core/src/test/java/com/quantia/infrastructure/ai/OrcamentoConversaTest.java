package com.quantia.infrastructure.ai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrcamentoConversaTest {

    @Test
    void historicoDescartaRodadaInteiraPreservandoUltimaConversa() {
        var ultima = List.<Message>of(new UserMessage("agora"), new AssistantMessage("resposta"));
        int limite = ultima.stream().mapToInt(m -> m.toString().length()).sum();
        var memoria = new MemoriaTemporaria(2, Duration.ofMinutes(30), Clock.systemUTC(), limite);
        memoria.saveAll("a", List.of(new UserMessage("x".repeat(1000)), new AssistantMessage("antiga"),
                ultima.get(0), ultima.get(1)));
        assertEquals(ultima, memoria.findByConversationId("a"));
        memoria.saveAll("a", List.of(new UserMessage("x".repeat(1000)), new AssistantMessage("antiga")));
        assertTrue(memoria.findByConversationId("a").isEmpty());
    }

    @Test
    void sessoesSaoIsoladasELimitadas() {
        var inicio = Instant.parse("2026-01-01T00:00:00Z");
        var sessoes = new SessoesConversa(1, Duration.ofMinutes(30), Clock.fixed(inicio, ZoneOffset.UTC));
        sessoes.obter("a").ticket("PETR4");
        assertNull(sessoes.obter("b").ticket());
        assertNull(sessoes.obter("a").ticket());
    }

    @Test
    void registraExecucaoERepeticoesSaoLimitadas() {
        var registro = new RegistroFerramentas();
        registro.resultado(new ResultadoFerramenta("criarCarteira", ResultadoFerramenta.Status.ERRO, "falha"));
        assertEquals(ResultadoFerramenta.Status.ERRO, registro.resultados().getFirst().status());
        registro.antesDaChamada("listar", "{}");
        registro.antesDaChamada("listar", "{}");
        assertThrows(IllegalStateException.class, () -> registro.antesDaChamada("listar", "{}"));
    }

}
