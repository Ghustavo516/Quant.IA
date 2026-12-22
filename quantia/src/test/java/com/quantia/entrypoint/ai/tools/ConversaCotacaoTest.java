package com.quantia.entrypoint.ai.tools;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

class ConversaCotacaoTest {

    private final CotacaoMercadoUseCase cotacoes = mock(CotacaoMercadoUseCase.class);

    private final MercadoPort brapi = mock(MercadoPort.class);

    private final CotacaoMercadoTools ferramenta = new CotacaoMercadoTools(cotacoes, brapi);

    @Test
    void consultaTickerEFormataResultado() {
        when(cotacoes.consultarCotacao("PETR4"))
                .thenReturn(
                        new CotacaoDomain("PETR4", new BigDecimal("35.50"), new Date(), "BRAPI"));

        assertTrue(ferramenta.consultarComContexto("PETR4", null).contains("R$ 35,50"));
    }

    @Test
    void nomeComEspacosPesquisaTickersDiretamente() {
        when(brapi.buscarAtivos("Itaú Unibanco"))
                .thenReturn(
                        List.of(
                                new AtivoEncontradoDomain("ITUB3", "Itaú ON"),
                                new AtivoEncontradoDomain("ITUB4", "Itaú PN")));

        String resposta = ferramenta.consultarComContexto("Itaú Unibanco", null);

        assertTrue(resposta.contains("ITUB3"));
        assertTrue(resposta.contains("ITUB4"));
        verify(brapi).buscarAtivos("Itaú Unibanco");
        verifyNoInteractions(cotacoes);
    }

    @Test
    void ativoAusenteRetornaErroClaro() {
        when(cotacoes.consultarCotacao("ZZZZ3"))
                .thenThrow(new ResourceNotFoundException("Sem cotação"));
        assertTrue(
                ferramenta.consultarComContexto("ZZZZ3", null).contains("Não encontrei cotação"));
    }
}
