package com.quantia.infrastructure.client.mercado;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import com.quantia.domain.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

class YahooFinanceClientTest {

    private static final Instant AGORA = Instant.parse("2026-12-22T22:00:00Z");
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 22);
    private static final long INICIO = Instant.parse("2026-12-22T14:30:00Z").getEpochSecond();
    private static final long FIM = Instant.parse("2026-12-22T21:00:00Z").getEpochSecond();

    @Test
    void preservaPrecoDolarHorarioEFonteSemConversao() {
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo(url("GOOGL", "range=5d")))
                .andExpect(header("User-Agent", "QuantIA/1.0"))
                .andRespond(withSuccess(chart("GOOGL", "USD", AGORA.minusSeconds(30).getEpochSecond()), MediaType.APPLICATION_JSON));
        var cotacao = cenario.client().consultarAtivo("GOOGL");
        assertEquals("GOOGL", cotacao.getAtivo());
        assertEquals(0, new BigDecimal("289.92").compareTo(cotacao.getPreco()));
        assertEquals("USD", cotacao.getMoeda());
        assertEquals("America/New_York", cotacao.getFusoHorario());
        assertEquals("NasdaqGS", cotacao.getBolsa());
        assertEquals(AGORA.minusSeconds(30), cotacao.getData().toInstant());
        assertEquals("Yahoo Finance", cotacao.getFonte());
        cenario.server().verify();
    }

    @Test
    void codigoB3RecebeSufixoUmaVezERetornaCodigoLocalEMoedaReal() {
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo(url("TOTS3.SA", "range=5d"))).andRespond(withSuccess(
            chart("TOTS3.SA", "BRL", AGORA.minusSeconds(30).getEpochSecond()), MediaType.APPLICATION_JSON));
        var cotacao = cenario.client().consultarAtivo("tots3");
        assertEquals("TOTS3", cotacao.getAtivo());
        assertEquals("BRL", cotacao.getMoeda());
        assertEquals("TOTS3.SA", YahooFinanceClient.simbolo("TOTS3.SA"));
        assertEquals("TOTS3", YahooFinanceClient.codigoLocal("TOTS3.SA"));
        assertEquals("SAP.DE", YahooFinanceClient.codigoLocal("SAP.DE"));
        assertEquals("B5P211.SA", YahooFinanceClient.simbolo("B5P211"));
        assertEquals("B5MB11.SA", YahooFinanceClient.simbolo("B5MB11"));
        assertEquals("B5P211", YahooFinanceClient.codigoLocal("B5P211.SA"));
        cenario.server().verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"simbolo", "precoZero", "precoNegativo", "semPreco", "semMoeda", "semFuso", "fusoInvalido", "futuro", "semHorario"})
    void naoAceitaMetadadosIncompletosOuDeOutroAtivo(String defeito) {
        String resposta = chart("GOOGL", "USD", AGORA.minusSeconds(30).getEpochSecond());
        resposta = switch (defeito) {
            case "simbolo" -> resposta.replace("\"symbol\":\"GOOGL\"", "\"symbol\":\"GOOG\"");
            case "precoZero" -> resposta.replace("\"regularMarketPrice\":289.92", "\"regularMarketPrice\":0");
            case "precoNegativo" -> resposta.replace("\"regularMarketPrice\":289.92", "\"regularMarketPrice\":-10");
            case "semPreco" -> resposta.replace("\"regularMarketPrice\":289.92", "\"regularMarketPrice\":null");
            case "semMoeda" -> resposta.replace("\"currency\":\"USD\"", "\"currency\":null");
            case "semFuso" -> resposta.replace("\"exchangeTimezoneName\":\"America/New_York\"", "\"exchangeTimezoneName\":null");
            case "fusoInvalido" -> resposta.replace("America/New_York", "fuso/inexistente");
            case "futuro" -> chart("GOOGL", "USD", AGORA.plusSeconds(3600).getEpochSecond());
            case "semHorario" -> chart("GOOGL", "USD", 0);
            default -> throw new IllegalArgumentException(defeito);
        };
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo(url("GOOGL", "range=5d"))).andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));
        assertThrows(ResourceNotFoundException.class, () -> cenario.client().consultarAtivo("GOOGL"));
        cenario.server().verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"chart\":{\"result\":null,\"error\":{\"code\":\"Not Found\"}}}",
        "{\"chart\":{\"result\":[],\"error\":null}}", "{}"})
    void respostaSemResultadoNaoViraCotacao(String resposta) {
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo(url("GOOGL", "range=5d"))).andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));
        assertThrows(ResourceNotFoundException.class, () -> cenario.client().consultarAtivo("GOOGL"));
    }

    @Test
    void falhaHttpPropagaParaTratamentoSemFabricarResultado() {
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo(url("GOOGL", "range=5d"))).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));
        assertThrows(HttpClientErrorException.class, () -> cenario.client().consultarAtivo("GOOGL"));
    }

    @Test
    void fechamentoHojeNaoUsaCloseParcialDoPregaoAberto() {
        var cenario = cenario(Instant.parse("2026-12-22T18:00:00Z"));
        cenario.server().expect(requestTo(urlData("GOOGL", HOJE))).andRespond(withSuccess(
            chart("GOOGL", "USD", AGORA.minusSeconds(30).getEpochSecond()), MediaType.APPLICATION_JSON));
        assertNull(cenario.client().consultarFechamento("GOOGL", HOJE));
        cenario.server().verify();
    }

    @Test
    void ultimoFechamentoPulaHojeEnquantoSessaoEstaAberta() {
        var cenario = cenario(Instant.parse("2026-12-22T18:00:00Z"));
        cenario.server().expect(requestTo(url("GOOGL", "range=1mo"))).andRespond(withSuccess(
            chart("GOOGL", "USD", AGORA.minusSeconds(30).getEpochSecond()), MediaType.APPLICATION_JSON));
        var fechamento = cenario.client().consultarFechamento("GOOGL", null);
        assertNotNull(fechamento);
        assertEquals(HOJE.minusDays(1), fechamento.data());
        assertEquals(0, new BigDecimal("280.15").compareTo(fechamento.preco()));
    }

    @Test
    void fechamentoHojeAguardaMargemDeAtualizacaoDaFonte() {
        var cenario = cenario(Instant.parse("2026-12-22T21:10:00Z"));
        cenario.server().expect(requestTo(urlData("GOOGL", HOJE))).andRespond(withSuccess(
            chart("GOOGL", "USD", AGORA.minusSeconds(30).getEpochSecond()), MediaType.APPLICATION_JSON));
        assertNull(cenario.client().consultarFechamento("GOOGL", HOJE));
    }

    @Test
    void fechamentoEncerradoUsaCloseBrutoEmVezDeAdjcloseOuPrecoAtual() {
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo(urlData("GOOGL", HOJE))).andRespond(withSuccess(
            chart("GOOGL", "USD", AGORA.minusSeconds(30).getEpochSecond()), MediaType.APPLICATION_JSON));
        var fechamento = cenario.client().consultarFechamento("GOOGL", HOJE);
        assertNotNull(fechamento);
        assertEquals(0, new BigDecimal("288.57").compareTo(fechamento.preco()));
        assertEquals(HOJE, fechamento.data());
        assertEquals("USD", fechamento.moeda());
        assertTrue(fechamento.fonte().contains("campo close"));
    }

    @Test
    void dataAntigaUsaPeriodoExplicitoEmVezDeLimitarHistoricoAoMesCorrente() {
        LocalDate dia = LocalDate.of(2025, 2, 10);
        var cenario = cenario(AGORA);
        String resposta = chart("GOOGL", "USD", AGORA.minusSeconds(30).getEpochSecond())
                .replace(Long.toString(INICIO), Long.toString(dia.atTime(14, 30).toEpochSecond(ZoneOffset.UTC)));
        cenario.server().expect(requestTo(urlData("GOOGL", dia))).andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));
        var fechamento = cenario.client().consultarFechamento("GOOGL", dia);
        assertNotNull(fechamento);
        assertEquals(dia, fechamento.data());
    }

    @Test
    void diaSemNegociacaoNaoDevolveFechamentoDeOutroDia() {
        var cenario = cenario(AGORA);
        LocalDate dia = HOJE.minusDays(2);
        cenario.server().expect(requestTo(urlData("GOOGL", dia))).andRespond(withSuccess(
            chart("GOOGL", "USD", AGORA.minusSeconds(30).getEpochSecond()), MediaType.APPLICATION_JSON));
        assertNull(cenario.client().consultarFechamento("GOOGL", dia));
    }

    @Test
    void pesquisaPreservaNomeBolsaSetorEFiltraInstrumentosSemIdentificacao() {
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo("https://yahoo.test/v1/finance/search?q=Alphabet&quotesCount=12&newsCount=0"))
                .andRespond(withSuccess("""
                    {"quotes":[{"symbol":"GOOGL","longname":"Alphabet Inc.","quoteType":"EQUITY",
                    "exchDisp":"NasdaqGS","sectorDisp":"Technology"},
                    {"symbol":"GOGL34.SA","shortname":"Alphabet BDR","quoteType":"EQUITY","exchDisp":"São Paulo"},
                    {"symbol":"GOOGL","quoteType":"EQUITY"},
                    {"symbol":"INVALID","longname":"Opção","quoteType":"OPTION"},null]}
                    """, MediaType.APPLICATION_JSON));
        var encontrados = cenario.client().buscarAtivos("google");
        assertEquals(2, encontrados.size());
        assertEquals("GOOGL", encontrados.getFirst().ticket());
        assertEquals("Alphabet Inc.", encontrados.getFirst().nome());
        assertEquals("NasdaqGS", encontrados.getFirst().bolsa());
        assertEquals("Technology", encontrados.getFirst().setor());
        assertEquals("Yahoo Finance", encontrados.getFirst().fonte());
        assertEquals("EQUITY", encontrados.getFirst().tipo());
        assertEquals("GOGL34", encontrados.getLast().ticket());
    }

    @Test
    void aliasGooglePesquisaEmpresaLegalSemInferirTickersOuIncluirDerivadosTokenizados() {
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo("https://yahoo.test/v1/finance/search?q=Alphabet&quotesCount=12&newsCount=0"))
                .andRespond(withSuccess("""
                    {"quotes":[{"symbol":"GOOG","longname":"Alphabet Inc.","quoteType":"EQUITY","exchDisp":"NASDAQ"},
                    {"symbol":"GOOGL","longname":"Alphabet Inc.","quoteType":"EQUITY","exchDisp":"NASDAQ"},
                    {"symbol":"FAKE-USD","longname":"Alphabet Tokenized Stock","quoteType":"CRYPTOCURRENCY"},
                    {"symbol":"ETF1","longname":"Alphabet Leveraged ETF","quoteType":"ETF"},
                    {"symbol":"TRACKER.ST","longname":"Google Tracker","quoteType":"EQUITY"}]}
                    """, MediaType.APPLICATION_JSON));
        var encontrados = cenario.client().buscarAtivos("Google");
        assertEquals(java.util.List.of("GOOG", "GOOGL"), encontrados.stream().map(a -> a.ticket()).toList());
        cenario.server().verify();
    }

    @Test
    void indiceInformaUnidadePontosEmVezDeValorMonetario() {
        var cenario = cenario(AGORA);
        String resposta = chart("^IXIC", "USD", AGORA.minusSeconds(30).getEpochSecond())
                .replace("\"regularMarketPrice\":", "\"instrumentType\":\"INDEX\",\"regularMarketPrice\":");
        cenario.server().expect(requestTo(url("^IXIC", "range=5d"))).andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));
        var cotacao = cenario.client().consultarAtivo("^IXIC");
        assertEquals("PONTOS", cotacao.getUnidade());
        assertEquals("USD", cotacao.getMoeda());
    }

    @Test
    void fechamentoIndiceTambemPreservaUnidadePontos() {
        var cenario = cenario(AGORA);
        String resposta = chart("^IXIC", "USD", AGORA.minusSeconds(30).getEpochSecond())
                .replace("\"regularMarketPrice\":", "\"instrumentType\":\"INDEX\",\"regularMarketPrice\":");
        cenario.server().expect(requestTo(urlData("^IXIC", HOJE))).andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));
        assertEquals("PONTOS", cenario.client().consultarFechamento("^IXIC", HOJE).unidade());
    }

    @Test
    void b3AguardaUltimaCotacaoRegularMesmoAposFimPosMercado() {
        Instant ultima = Instant.parse("2026-12-22T21:05:56Z");
        var cedo = cenario(ultima.plusSeconds(5 * 60));
        String resposta = chartB3(ultima);
        cedo.server().expect(requestTo(urlData("TOTS3.SA", HOJE))).andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));
        assertNull(cedo.client().consultarFechamento("TOTS3", HOJE));

        var depois = cenario(ultima.plusSeconds(16 * 60));
        depois.server().expect(requestTo(urlData("TOTS3.SA", HOJE))).andRespond(withSuccess(resposta, MediaType.APPLICATION_JSON));
        var fechamento = depois.client().consultarFechamento("TOTS3", HOJE);
        assertNotNull(fechamento);
        assertTrue(fechamento.fonte().contains("reportado"));
    }

    @Test
    void b3NaoConfirmaFechamentoAs17h15SePosMercadoTerminaAs18h() {
        var cenario = cenario(Instant.parse("2026-12-22T20:20:00Z"));
        cenario.server().expect(requestTo(urlData("TOTS3.SA", HOJE))).andRespond(withSuccess(
            chartB3(Instant.parse("2026-12-22T20:19:00Z")), MediaType.APPLICATION_JSON));
        assertNull(cenario.client().consultarFechamento("TOTS3", HOJE));
    }

    @Test
    void metadadoDeCotacaoAnteriorNaoConfirmaVelaDeHoje() {
        var cenario = cenario(AGORA);
        cenario.server().expect(requestTo(urlData("GOOGL", HOJE))).andRespond(withSuccess(
            chart("GOOGL", "USD", AGORA.minusSeconds(86400).getEpochSecond()), MediaType.APPLICATION_JSON));
        assertNull(cenario.client().consultarFechamento("GOOGL", HOJE));
    }

    private static String chartB3(Instant ultima) {
        long fimB3 = Instant.parse("2026-12-22T20:00:00Z").getEpochSecond();
        long fimPos = Instant.parse("2026-12-22T21:00:00Z").getEpochSecond();
        return chart("TOTS3.SA", "BRL", ultima.getEpochSecond()).replace("America/New_York", "America/Sao_Paulo")
                .replace("NasdaqGS", "São Paulo")
                .replace("\"end\":" + FIM + "}}", "\"end\":" + fimB3 + "},\"post\":{\"end\":" + fimPos + "}}");
    }

    private static Cenario cenario(Instant agora) {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new YahooFinanceClient(builder, "https://yahoo.test", Clock.fixed(agora, ZoneOffset.UTC));
        return new Cenario(client, server);
    }

    private static String url(String codigo, String periodo) {
        return "https://yahoo.test/v8/finance/chart/" + codigo.replace("^", "%5E") + "?" + periodo + "&interval=1d&includePrePost=false";
    }

    private static String urlData(String codigo, LocalDate dia) {
        return url(codigo, "period1=" + dia.minusDays(1).atStartOfDay(ZoneOffset.UTC).toEpochSecond()
                + "&period2=" + dia.plusDays(2).atStartOfDay(ZoneOffset.UTC).toEpochSecond());
    }

    private static String chart(String simbolo, String moeda, long horario) {
        return """
            {"chart":{"error":null,"result":[{"meta":{"symbol":"%s","currency":"%s",
            "regularMarketPrice":289.92,"regularMarketTime":%d,"exchangeTimezoneName":"America/New_York",
            "fullExchangeName":"NasdaqGS","currentTradingPeriod":{"regular":{"start":%d,"end":%d}}},
            "timestamp":[%d,%d],"indicators":{"quote":[{"close":[280.15,288.57]}],
            "adjclose":[{"adjclose":[180.15,188.57]}]}}]}}
            """.formatted(simbolo, moeda, horario, INICIO, FIM, INICIO - 86400, INICIO);
    }

    private record Cenario(YahooFinanceClient client, MockRestServiceServer server) {
    }
}
