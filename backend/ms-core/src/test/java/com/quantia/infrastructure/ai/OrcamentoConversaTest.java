package com.quantia.infrastructure.ai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
    void assuntosInequivocosReduzemFerramentasSemLimitarPedidoComposto() {
        var carteira = ferramenta("listarMinhasCarteiras");
        var alerta = ferramenta("criarAlertaPreco");
        var cotacao = ferramenta("consultarCotacao");
        var seletor = new FerramentasDoChat(new ToolCallback[]{carteira, alerta, cotacao});
        assertEquals(List.of(carteira), seletor.selecionar("minhas carteiras"));
        assertEquals(List.of(alerta), seletor.selecionar("Crie um alerta para TEST5 quando o preço for maior ou igual a R$ 40,00."));
        assertEquals(3, seletor.selecionar("mostre minhas carteiras e crie um alerta").size());
        assertTrue(seletor.selecionar("o que é renda fixa?").isEmpty());
        var estado = new EstadoConversa();
        estado.aguardarLancamento();
        assertEquals(List.of(carteira), seletor.selecionar("dez unidades", estado));
    }

    @Test
    void falhaDaFerramentaNaoContaComoSucessoERepeticoesSaoLimitadas() {
        var registro = new RegistroFerramentas();
        registro.resultado(new ResultadoFerramenta("criarCarteira", ResultadoFerramenta.Status.ERRO, "falha"));
        assertTrue(registro.algumaExecutada(Set.of("criarCarteira")));
        assertFalse(registro.algumSucesso(Set.of("criarCarteira")));
        registro.antesDaChamada("listar", "{}");
        registro.antesDaChamada("listar", "{}");
        assertThrows(IllegalStateException.class, () -> registro.antesDaChamada("listar", "{}"));
    }

    private ToolCallback ferramenta(String nome) {
        var ferramenta = mock(ToolCallback.class);
        when(ferramenta.getToolDefinition()).thenReturn(ToolDefinition.builder().name(nome)
                .description(nome).inputSchema("{}").build());
        return ferramenta;
    }
}
