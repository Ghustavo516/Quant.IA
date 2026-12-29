package com.quantia.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.model.EstadoConversa;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.model.ToolContext;
import java.util.Map;

class ConsultasMercadoConversaTest {
    private final CotacaoMercadoTools tools = mock(CotacaoMercadoTools.class);
    private final ConsultasMercadoConversa consultas = new ConsultasMercadoConversa(tools);
    private final EstadoConversa estado = new EstadoConversa();
    private final ToolContext contexto = new ToolContext(Map.of("estadoConversa", estado));

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "qual o valor da totvs?|totvs", "qual a cotação de TOTS3 hoje?|TOTS3",
        "qual o valor da ação do google na bolsa da nasdarq|google", "me mostre o valor de GOOGL na Nasdaq hoje|GOOGL",
        "qual o preço de GOOG?|GOOG", "e a cotação dela agora?|NULL", "qual o valor dela|NULL",
        "  qual o valor da totvs?  |totvs", "itub4|ITUB4", "GOOGL|GOOGL", "TOTS3.SA|TOTS3",
        "quanto está custando a ação da Petrobras?|Petrobras"
    })
    void extraiTermoOriginalSemInventarTicker(String pergunta, String termo) {
        String esperado = "NULL".equals(termo) ? null : termo;
        when(tools.consultarComContexto(esperado, contexto)).thenReturn("FONTE");
        assertEquals("FONTE", consultas.responder(pergunta, estado, contexto).orElseThrow());
        verify(tools).consultarComContexto(esperado, contexto);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "queria saber mais sobre o itau|itau", "o banco itau|itau",
        "Vamos ver sobre a Google, me fale mais sobre ela.|Google",
        "vamos ver sobre a google entao, me falei mais sobre ela|google"
    })
    void pesquisaEmpresaSemConverterParaTickerDoModelo(String pergunta, String termo) {
        when(tools.pesquisarAtivos(termo, contexto)).thenReturn("PESQUISA");
        assertEquals("PESQUISA", consultas.responder(pergunta, estado, contexto).orElseThrow());
        verify(tools).pesquisarAtivos(termo, contexto);
    }

    @ParameterizedTest
    @ValueSource(strings = {"quero o valor que ela fechou hoje na bolsa de valores",
        "quero o valor que fechou hoje a bolsa de valores?", "qual o fechamento dela hoje?"})
    void fechamentoContextualNaoPesquisaFraseOuUsaUltimaCotacao(String pergunta) {
        when(tools.consultarFechamento(null, "hoje", contexto)).thenReturn("FECHAMENTO");
        assertEquals("FECHAMENTO", consultas.responder(pergunta, estado, contexto).orElseThrow());
        verify(tools).consultarFechamento(null, "hoje", contexto);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Cadastre PETR4, Petrobras, ACAO", "Crie uma carteira chamada Principal",
        "Registre compra de 10 PETR4 por R$ 30", "Crie alerta de PETR4 entre 30 e 35",
        "Liste minhas carteiras", "Qual saldo da carteira?", "Consulte minhas posições",
        "O que é uma ação?", "Explique cotação com exemplo hipotético", "ola esta acordado?"})
    void naoDesviaOperacoesOuConceitosParaMercado(String pergunta) {
        assertTrue(consultas.responder(pergunta, estado, contexto).isEmpty());
        verifyNoInteractions(tools);
    }

    @Test
    void confirmacaoDeLeituraContinuaSemNovaAutorizacao() {
        estado.consultaMercado("COTACAO", null);
        when(tools.consultarComContexto(null, contexto)).thenReturn("PRECO");
        assertEquals("PRECO", consultas.responder("me mostre mesmo assim", estado, contexto).orElseThrow());
    }

    @Test
    void consultaTodosTickersSolicitadosSemIgnorarOSegundo() {
        when(tools.consultarComContexto("TOTS3", contexto)).thenReturn("31,41");
        when(tools.consultarComContexto("GOOGL", contexto)).thenReturn("289,92");
        assertEquals("31,41\n\n289,92", consultas.responder("Qual o preço de TOTS3 e GOOGL?", estado, contexto).orElseThrow());
        verify(tools).consultarComContexto("TOTS3", contexto);
        verify(tools).consultarComContexto("GOOGL", contexto);
    }

    @Test
    void pedidoDePrecoRealComPalavraExemploNaoDesligaConsulta() {
        when(tools.consultarComContexto("PETR4", contexto)).thenReturn("PRECO_VERIFICADO");
        assertEquals("PRECO_VERIFICADO", consultas.responder("Qual o preço real de PETR4 hoje? Dê um exemplo.", estado, contexto).orElseThrow());
    }
}
