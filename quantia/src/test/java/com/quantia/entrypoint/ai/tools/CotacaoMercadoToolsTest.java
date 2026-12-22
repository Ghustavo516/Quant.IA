package com.quantia.entrypoint.ai.tools;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.model.EstadoConversa;
import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

class CotacaoMercadoToolsTest {
    private final CotacaoMercadoUseCase cotacoes = mock(CotacaoMercadoUseCase.class);

    private final MercadoPort brapi = mock(MercadoPort.class);

    private final CotacaoMercadoTools ferramentas = new CotacaoMercadoTools(cotacoes, brapi);

    @Test
    void pesquisaNomeEConsultaAtivoIdentificado() {
        when(cotacoes.consultarCotacao("EMBJ3"))
                .thenReturn(
                        new CotacaoDomain("EMBJ3", new BigDecimal("30.50"), new Date(), "BRAPI"));
        when(brapi.buscarAtivos("embrar"))
                .thenReturn(List.of(new AtivoEncontradoDomain("EMBJ3", "EMBRAER")));
        String resposta = ferramentas.consultarComContexto("embrar", null);
        assertTrue(resposta.contains("EMBJ3"));
        assertTrue(resposta.contains("R$ 30,50"));
        verify(cotacoes).consultarCotacao("EMBJ3");
    }

    @Test
    void pesquisaIgnoraDuplicataFracionariaEProximaPerguntaUsaTickerSelecionado() {
        when(brapi.buscarAtivos("Embraer"))
                .thenReturn(
                        List.of(
                                new AtivoEncontradoDomain("EMBJ3", "EMBRAER S.A."),
                                new AtivoEncontradoDomain("EMBJ3F", "EMBRAER S.A.")));
        when(cotacoes.consultarCotacao("EMBJ3"))
                .thenReturn(
                        new CotacaoDomain("EMBJ3", new BigDecimal("30.50"), new Date(), "BRAPI"));
        var estado = new EstadoConversa();
        var contexto = new ToolContext(Map.of("estadoConversa", estado));

        assertTrue(ferramentas.consultarComContexto("Embraer", contexto).contains("R$ 30,50"));
        assertEquals("EMBJ3", estado.ticket());
        assertTrue(ferramentas.consultarComContexto(null, contexto).contains("R$ 30,50"));
        verify(brapi, times(1)).buscarAtivos("Embraer");
        verify(cotacoes, times(2)).consultarCotacao("EMBJ3");
    }

    @Test
    void tickerNaoEncontradoNaoRepeteConsultaNemExigeContexto() {
        when(cotacoes.consultarCotacao("PETR4"))
                .thenThrow(
                        HttpClientErrorException.create(
                                HttpStatus.NOT_FOUND, "ausente", null, new byte[0], null));
        when(brapi.buscarAtivos("PETR4"))
                .thenReturn(List.of(new AtivoEncontradoDomain("PETR4", "PETROBRAS")));

        assertTrue(ferramentas.consultarComContexto("PETR4", null).contains("Confira o ticker"));
        verify(cotacoes, times(1)).consultarCotacao("PETR4");
    }

    @Test
    void limiteDeConsultasRetornaMensagemClara() {
        when(cotacoes.consultarCotacao("PETR4"))
                .thenThrow(
                        HttpClientErrorException.create(
                                HttpStatus.TOO_MANY_REQUESTS, "limite", null, new byte[0], null));
        assertTrue(ferramentas.consultarComContexto("PETR4", null).contains("limite de consultas"));
    }

    @Test
    void timeoutNaoExibeDetalhesDeRede() {
        when(cotacoes.consultarCotacao("PETR4"))
                .thenThrow(new ResourceAccessException("detalhe interno"));
        String resposta = ferramentas.consultarComContexto("PETR4", null);
        assertTrue(resposta.contains("indisponível"));
        assertFalse(resposta.contains("detalhe interno"));
    }
}
