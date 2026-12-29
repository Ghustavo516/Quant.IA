package com.quantia.infrastructure.client.mercado;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.FechamentoDomain;
import com.quantia.infrastructure.client.brapi.BrapiClient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

class MercadoClientTest {
    private final BrapiClient brapi = mock(BrapiClient.class);
    private final YahooFinanceClient yahoo = mock(YahooFinanceClient.class);
    private final MercadoClient client = new MercadoClient(brapi, yahoo);

    @Test
    void usaBrapiParaTickerB3NormalizadoSemRequisicaoExtra() {
        var cotacao = cotacao();
        when(brapi.consultarAtivo("TOTS3")).thenReturn(cotacao);
        assertSame(cotacao, client.consultarAtivo("tots3.sa"));
        verifyNoInteractions(yahoo);
    }

    @Test
    void tickerAmericanoNaoEEnviadoParaBrapi() {
        var cotacao = cotacao();
        cotacao.setAtivo("GOOGL");
        cotacao.setMoeda("USD");
        when(yahoo.consultarAtivo("GOOGL")).thenReturn(cotacao);
        assertSame(cotacao, client.consultarAtivo("googl"));
        verifyNoInteractions(brapi);
    }

    @Test
    void etfComDigitosNoPrefixoContinuaNoMercadoBrasileiro() {
        var cotacao = cotacao();
        cotacao.setAtivo("B5P211");
        when(brapi.consultarAtivo("B5P211")).thenReturn(cotacao);
        assertSame(cotacao, client.consultarAtivo("B5P211.SA"));
        verifyNoInteractions(yahoo);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ausente", "outroTicker", "semData", "futuro", "negativo", "zero", "semMoeda", "moedaErrada", "falhaHttp"})
    void dadosBrapiInvalidosTentamFonteAlternativa(String defeito) {
        var cotacao = cotacao();
        switch (defeito) {
            case "outroTicker" -> cotacao.setAtivo("PETR4");
            case "semData" -> cotacao.setData(null);
            case "futuro" -> cotacao.setData(Date.from(Instant.now().plusSeconds(3600)));
            case "negativo" -> cotacao.setPreco(new BigDecimal("-1"));
            case "zero" -> cotacao.setPreco(BigDecimal.ZERO);
            case "semMoeda" -> cotacao.setMoeda(null);
            case "moedaErrada" -> cotacao.setMoeda("USD");
            default -> { }
        }
        if ("falhaHttp".equals(defeito)) {
            when(brapi.consultarAtivo("TOTS3")).thenThrow(new ResourceAccessException("teste"));
        } else {
            when(brapi.consultarAtivo("TOTS3")).thenReturn("ausente".equals(defeito) ? null : cotacao);
        }
        var alternativa = cotacao();
        alternativa.setFonte("Yahoo Finance");
        when(yahoo.consultarAtivo("TOTS3")).thenReturn(alternativa);
        assertSame(alternativa, client.consultarAtivo("TOTS3"));
        verify(yahoo).consultarAtivo("TOTS3");
    }

    @Test
    void pesquisaNormalizaAcentoEEliminaDuplicataFracionariaSemTrocarClasse() {
        when(brapi.buscarAtivos("Itau")).thenReturn(Arrays.asList(new AtivoEncontradoDomain("ITUB4", "Itaú PN"),
            new AtivoEncontradoDomain("ITUB4F", "Itaú PN"), new AtivoEncontradoDomain("ITUB3", "Itaú ON"),
            new AtivoEncontradoDomain("ITUB4", "Itaú duplicado"), null));
        var ativos = client.buscarAtivos(" Itaú ");
        assertEquals(List.of("ITUB4", "ITUB3"), ativos.stream().map(AtivoEncontradoDomain::ticket).toList());
        verify(yahoo).buscarAtivos("Itau");
    }

    @Test
    void pesquisaCombinaBdrEAcoesAmericanasSemOcultarClasseOuBolsa() {
        when(brapi.buscarAtivos("Apple")).thenReturn(List.of(new AtivoEncontradoDomain("AAPL34", "Apple BDR")));
        when(yahoo.buscarAtivos("Apple")).thenReturn(List.of(
            new AtivoEncontradoDomain("AAPL", "Apple Inc.", "NasdaqGS", "Technology", "Yahoo Finance"),
            new AtivoEncontradoDomain("AAPL34.SA", "Apple BDR", "São Paulo", null, "Yahoo Finance")));
        var ativos = client.buscarAtivos("Apple");
        assertEquals(List.of("AAPL34", "AAPL"), ativos.stream().map(AtivoEncontradoDomain::ticket).toList());
        assertEquals("NasdaqGS", ativos.getLast().bolsa());
    }

    @Test
    void indisponibilidadeYahooPreservaPesquisaBrapiValida() {
        var ativos = List.of(new AtivoEncontradoDomain("TOTS3", "TOTVS S.A."));
        when(brapi.buscarAtivos("Totvs")).thenReturn(ativos);
        when(yahoo.buscarAtivos("Totvs")).thenThrow(new ResourceAccessException("Yahoo indisponível"));
        assertEquals(ativos, client.buscarAtivos("Totvs"));
    }

    @Test
    void pesquisaGlobalFuncionaSeEmpresaNaoConstaNaPesquisaB3() {
        when(brapi.buscarAtivos("Google")).thenReturn(List.of());
        var ativos = List.of(new AtivoEncontradoDomain("GOOGL", "Alphabet Inc.", "NasdaqGS", "Technology", "Yahoo Finance"));
        when(yahoo.buscarAtivos("Google")).thenReturn(ativos);
        assertEquals(ativos, client.buscarAtivos("Google"));
    }

    @Test
    void tickerEstrangeiroTerminadoEmFNaoETratadoComoFracionarioB3() {
        when(brapi.buscarAtivos("QQQ")).thenReturn(List.of());
        var ativos = List.of(new AtivoEncontradoDomain("QQQ", "Nasdaq ETF", "Nasdaq", null, "Yahoo Finance"),
            new AtivoEncontradoDomain("QQQF", "ETF distinto", "Nasdaq", null, "Yahoo Finance"));
        when(yahoo.buscarAtivos("QQQ")).thenReturn(ativos);
        assertEquals(ativos, client.buscarAtivos("QQQ"));
    }

    @Test
    void falhaBrapiNaPesquisaNaoImpedePesquisaGlobal() {
        when(brapi.buscarAtivos("Google")).thenThrow(new ResourceAccessException("Brapi indisponível"));
        var ativos = List.of(new AtivoEncontradoDomain("GOOGL", "Alphabet Inc."));
        when(yahoo.buscarAtivos("Google")).thenReturn(ativos);
        assertEquals(ativos, client.buscarAtivos("Google"));
    }

    @Test
    void falhaDeAmbasFontesNaoEConvertidaEmEmpresaInexistente() {
        var falhaBrapi = new ResourceAccessException("Brapi indisponível");
        var falhaYahoo = new ResourceAccessException("Yahoo indisponível");
        when(brapi.buscarAtivos("Google")).thenThrow(falhaBrapi);
        when(yahoo.buscarAtivos("Google")).thenThrow(falhaYahoo);
        assertSame(falhaYahoo, assertThrows(ResourceAccessException.class, () -> client.buscarAtivos("Google")));
        assertArrayEquals(new Throwable[] {falhaBrapi}, falhaYahoo.getSuppressed());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void pesquisaVaziaNaoConsultaRede(String termo) {
        assertTrue(client.buscarAtivos(termo).isEmpty());
        assertTrue(client.buscarAtivos(null).isEmpty());
        assertTrue(client.buscarAtivos("a".repeat(121)).isEmpty());
        verifyNoInteractions(brapi, yahoo);
    }

    @Test
    void fechamentoDelegadoMantemDataSolicitadaEMoeda() {
        LocalDate data = LocalDate.of(2026, 12, 21);
        var fechamento = new FechamentoDomain("GOOGL", new BigDecimal("289.92"), data, "USD", "NasdaqGS", "Yahoo Finance");
        when(yahoo.consultarFechamento("GOOGL", data)).thenReturn(fechamento);
        assertSame(fechamento, client.consultarFechamento("GOOGL", data));
        verifyNoInteractions(brapi);
    }

    private static CotacaoDomain cotacao() {
        return new CotacaoDomain("TOTS3", new BigDecimal("31.41"), Date.from(Instant.now().minusSeconds(30)), "BRAPI");
    }
}
