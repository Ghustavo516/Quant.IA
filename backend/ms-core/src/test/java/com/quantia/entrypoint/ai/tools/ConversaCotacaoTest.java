package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.BrapiPort;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.ai.RegistroFerramentas;
import com.quantia.infrastructure.ai.ResultadoFerramenta;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConversaCotacaoTest {

    private final CotacaoMercadoUseCase cotacoes = mock(CotacaoMercadoUseCase.class);

    private final BrapiPort brapi = mock(BrapiPort.class);

    private final CotacaoMercadoTools ferramenta = new CotacaoMercadoTools(cotacoes, brapi);

    @Test
    void consultaTickerERegistraResultado() {
        var registro = new RegistroFerramentas();
        var contexto = new ToolContext(Map.of("registroFerramentas", registro));
        when(cotacoes.consultarCotacao("PETR4"))
                .thenReturn(new CotacaoDomain("PETR4", new BigDecimal("35.50"), new Date(), "BRAPI"));

        assertTrue(ferramenta.consultarComContexto("PETR4", contexto).contains("R$ 35,50"));
        assertEquals(ResultadoFerramenta.Status.SUCESSO, registro.resultados().getFirst().status());
    }

    @Test
    void nomeApresentaTickersSemEscolherPelaPessoa() {
        when(cotacoes.consultarCotacao("Itau")).thenThrow(new ResourceNotFoundException("Sem cotação"));
        when(brapi.buscarAtivos("Itau")).thenReturn(List.of(
                new AtivoEncontradoDomain("ITUB3", "Itaú ON"),
                new AtivoEncontradoDomain("ITUB4", "Itaú PN")));

        String resposta = ferramenta.consultarComContexto("Itau", null);

        assertTrue(resposta.contains("ITUB3"));
        assertTrue(resposta.contains("ITUB4"));
        verify(brapi).buscarAtivos("Itau");
    }

    @Test
    void ativoAusenteRetornaErroClaro() {
        when(cotacoes.consultarCotacao("ZZZZ3")).thenThrow(new ResourceNotFoundException("Sem cotação"));
        assertTrue(ferramenta.consultarComContexto("ZZZZ3", null).contains("Não encontrei cotação"));
    }
}
