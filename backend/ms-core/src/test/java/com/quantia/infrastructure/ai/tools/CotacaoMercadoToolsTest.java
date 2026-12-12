package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.brapi.BrapiConsultaAtivoUseCase;
import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.domain.model.AtivoEncontradoDomain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CotacaoMercadoToolsTest {
    private final CotacaoUseCase cotacoes = mock(CotacaoUseCase.class);

    private final BrapiConsultaAtivoUseCase brapi = mock(BrapiConsultaAtivoUseCase.class);

    private final CotacaoMercadoTools ferramentas = new CotacaoMercadoTools(cotacoes, brapi);

    @Test
    void tickerInventadoNaoConsultaEmpresaErrada() {
        String resposta = ferramentas.consultarComContexto("EMBR4", new ToolContext(Map.of("mensagemUsuario", "qual o preço hoje?")));
        assertTrue(resposta.contains("ticker exato"));
        verifyNoInteractions(cotacoes, brapi);
    }

    @Test
    void erro404SugereAtivosSemExporCorpoHttp() {
        when(cotacoes.consultaCotacao("EMBRAR")).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "erro interno", null, new byte[0], null));
        when(brapi.buscarAtivos("embrar")).thenReturn(List.of(new AtivoEncontradoDomain("EMBJ3", "EMBRAER")));
        String resposta = ferramentas.consultar("embrar");
        assertTrue(resposta.contains("EMBJ3"));
        assertFalse(resposta.contains("erro interno"));
    }

    @Test
    void tickerNaoEncontradoNaoRepeteConsultaNemExigeContexto() {
        when(cotacoes.consultaCotacao("PETR4")).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "ausente", null, new byte[0], null));
        when(brapi.buscarAtivos("PETR4")).thenReturn(List.of(new AtivoEncontradoDomain("PETR4", "PETROBRAS")));

        assertTrue(ferramentas.consultar("PETR4").contains("Confira o ticker"));
        verify(cotacoes, times(1)).consultaCotacao("PETR4");
    }

    @Test
    void perguntaPorNomePesquisaBradescoEmVezDeRecusarTicker() {
        when(brapi.buscarAtivos("bradesco")).thenReturn(List.of(new AtivoEncontradoDomain("BBDC3", "BRADESCO ON"), new AtivoEncontradoDomain("BBDC4", "BRADESCO PN")));
        String resposta = ferramentas.consultarComContexto("BBDC4", new ToolContext(Map.of("mensagemUsuario", "qual o valor de bradesco")));
        assertTrue(resposta.contains("BBDC3"));
        assertTrue(resposta.contains("BBDC4"));
        assertFalse(resposta.contains("ticker exato"));
        verifyNoInteractions(cotacoes);
    }

    @ParameterizedTest
    @CsvSource({"qual o valor de bradesco,bradesco", "qual é o preço de bradesco?,bradesco", "qual é a cotação de PETR4?,PETR4", "qual o preço do banco do brasil hoje?,banco do brasil", "qual o preço da ação de embrar hoje,embrar", "cotação de Petrobras,Petrobras", "qual o preço da ação de PETR4.,PETR4"})
    void extraiNomeDaPergunta(String pergunta, String nome) {
        assertEquals(nome, CotacaoMercadoTools.nomeNaPergunta(pergunta).orElseThrow());
    }

    @Test
    void naoConfundeCarteiraPessoalComEmpresa() {
        assertTrue(CotacaoMercadoTools.nomeNaPergunta("qual o valor da minha carteira").isEmpty());
    }

    @Test
    void limiteDeConsultasRetornaMensagemClara() {
        when(cotacoes.consultaCotacao("PETR4")).thenThrow(HttpClientErrorException.create(HttpStatus.TOO_MANY_REQUESTS, "limite", null, new byte[0], null));
        assertTrue(ferramentas.consultar("PETR4").contains("limite de consultas"));
    }

    @Test
    void timeoutNaoExibeDetalhesDeRede() {
        when(cotacoes.consultaCotacao("PETR4")).thenThrow(new ResourceAccessException("detalhe interno"));
        String resposta = ferramentas.consultar("PETR4");
        assertTrue(resposta.contains("indisponível"));
        assertFalse(resposta.contains("detalhe interno"));
    }
}
