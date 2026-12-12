package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.BrapiPort;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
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
    private final CotacaoMercadoUseCase cotacoes = mock(CotacaoMercadoUseCase.class);

    private final BrapiPort brapi = mock(BrapiPort.class);

    private final CotacaoMercadoTools ferramentas = new CotacaoMercadoTools(cotacoes, brapi);


    @Test
    void erro404SugereAtivosSemExporCorpoHttp() {
        when(cotacoes.consultarCotacao("embrar")).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "erro interno", null, new byte[0], null));
        when(brapi.buscarAtivos("embrar")).thenReturn(List.of(new AtivoEncontradoDomain("EMBJ3", "EMBRAER")));
        String resposta = ferramentas.consultar("embrar");
        assertTrue(resposta.contains("EMBJ3"));
        assertFalse(resposta.contains("erro interno"));
    }

    @Test
    void tickerNaoEncontradoNaoRepeteConsultaNemExigeContexto() {
        when(cotacoes.consultarCotacao("PETR4")).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "ausente", null, new byte[0], null));
        when(brapi.buscarAtivos("PETR4")).thenReturn(List.of(new AtivoEncontradoDomain("PETR4", "PETROBRAS")));

        assertTrue(ferramentas.consultar("PETR4").contains("Confira o ticker"));
        verify(cotacoes, times(1)).consultarCotacao("PETR4");
    }




    @Test
    void limiteDeConsultasRetornaMensagemClara() {
        when(cotacoes.consultarCotacao("PETR4")).thenThrow(HttpClientErrorException.create(HttpStatus.TOO_MANY_REQUESTS, "limite", null, new byte[0], null));
        assertTrue(ferramentas.consultar("PETR4").contains("limite de consultas"));
    }

    @Test
    void timeoutNaoExibeDetalhesDeRede() {
        when(cotacoes.consultarCotacao("PETR4")).thenThrow(new ResourceAccessException("detalhe interno"));
        String resposta = ferramentas.consultar("PETR4");
        assertTrue(resposta.contains("indisponível"));
        assertFalse(resposta.contains("detalhe interno"));
    }
}
