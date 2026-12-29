package com.quantia.infrastructure.client.mercado;

import com.quantia.application.usecase.ValidadorPreco;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.FechamentoDomain;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Adaptador do endpoint público do Yahoo; indisponibilidade nunca vira preço estimado. */
@Component
public class YahooFinanceClient {

    private final RestClient client;
    private final Clock clock;

    @Autowired
    public YahooFinanceClient(RestClient.Builder builder,
            @Value("${mercado.yahoo.url:https://query1.finance.yahoo.com}") String url) {
        this(builder, url, Clock.systemUTC());
    }

    YahooFinanceClient(RestClient.Builder builder, String url, Clock clock) {
        this.client = builder.baseUrl(url).defaultHeader("User-Agent", "QuantIA/1.0")
                .defaultHeader("Accept", "application/json").build();
        this.clock = clock;
    }

    public List<AtivoEncontradoDomain> buscarAtivos(String termo) {
        String normalizado = Normalizer.normalize(termo.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        boolean aliasGoogle = "google".equals(normalizado);
        String pesquisa = aliasGoogle ? "Alphabet" : termo;
        JsonNode response = client.get().uri(b -> b.path("/v1/finance/search").queryParam("q", pesquisa)
                .queryParam("quotesCount", 12).queryParam("newsCount", 0).build()).retrieve().body(JsonNode.class);
        if (response == null) {
            return List.of();
        }
        var resultado = new ArrayList<AtivoEncontradoDomain>();
        for (JsonNode item : response.path("quotes")) {
            String tipo = texto(item, "quoteType");
            String simbolo = texto(item, "symbol");
            String nome = texto(item, "longname");
            if (nome == null) {
                nome = texto(item, "shortname");
            }
            if (aliasGoogle && (!"EQUITY".equals(tipo) || nome == null
                    || !nome.toLowerCase(Locale.ROOT).startsWith("alphabet"))) {
                continue;
            }
            if (simbolo != null && nome != null && List.of("EQUITY", "ETF", "INDEX", "CRYPTOCURRENCY")
                    .contains(tipo == null ? "" : tipo)) {
                resultado.add(new AtivoEncontradoDomain(codigoLocal(simbolo), nome,
                    texto(item, "exchDisp"), texto(item, "sectorDisp"), "Yahoo Finance", tipo));
            }
        }
        return List.copyOf(resultado);
    }

    public CotacaoDomain consultarAtivo(String codigo) {
        JsonNode result = chart(codigo, "5d");
        JsonNode meta = result.path("meta");
        validarSimbolo(codigo, meta);
        BigDecimal preco = decimal(meta.path("regularMarketPrice"));
        long horario = meta.path("regularMarketTime").asLong(0);
        String moeda = texto(meta, "currency");
        String fuso = texto(meta, "exchangeTimezoneName");
        if (!ValidadorPreco.valido(preco, 4, 15) || horario <= 0 || moeda == null || fuso == null
                || Instant.ofEpochSecond(horario).isAfter(clock.instant().plusSeconds(300))) {
            throw indisponivel(codigo);
        }
        zona(codigo, fuso);
        var cotacao = new CotacaoDomain(codigoLocal(texto(meta, "symbol")), preco,
            Date.from(Instant.ofEpochSecond(horario)), "Yahoo Finance");
        cotacao.setMoeda(moeda);
        cotacao.setBolsa(texto(meta, "fullExchangeName"));
        cotacao.setFusoHorario(fuso);
        cotacao.setUnidade(unidade(meta));
        return cotacao;
    }

    public FechamentoDomain consultarFechamento(String codigo, LocalDate data) {
        JsonNode result = chart(codigo, data);
        JsonNode meta = result.path("meta");
        validarSimbolo(codigo, meta);
        String fuso = texto(meta, "exchangeTimezoneName");
        String moeda = texto(meta, "currency");
        if (fuso == null || moeda == null) {
            throw indisponivel(codigo);
        }
        ZoneId zona = zona(codigo, fuso);
        JsonNode timestamps = result.path("timestamp");
        JsonNode precos = result.path("indicators").path("quote").path(0).path("close");
        JsonNode periodo = meta.path("currentTradingPeriod").path("regular");
        long fim = periodo.path("end").asLong(0);
        long inicio = periodo.path("start").asLong(0);
        long ultimaCotacao = meta.path("regularMarketTime").asLong(0);
        long fimPosMercado = meta.path("currentTradingPeriod").path("post").path("end").asLong(0);
        String bolsa = texto(meta, "fullExchangeName");
        boolean b3 = "America/Sao_Paulo".equals(fuso)
                && (simbolo(codigo).endsWith(".SA") || "^BVSP".equalsIgnoreCase(codigo));
        long limiteFechamento = b3 ? Math.max(Math.max(fim, fimPosMercado), ultimaCotacao) : fim;
        LocalDate hoje = LocalDate.now(clock.withZone(zona));
        for (int i = timestamps.size() - 1; i >= 0; i--) {
            Instant instante = Instant.ofEpochSecond(timestamps.path(i).asLong());
            LocalDate dia = instante.atZone(zona).toLocalDate();
            if (data != null && !dia.equals(data)) {
                continue;
            }
            if (dia.isAfter(hoje)) {
                continue;
            }
            // A vela diária do pregão em andamento é parcial, mesmo contendo um close.
            if (dia.equals(hoje) && (fim <= inicio || inicio <= 0
                    || !Instant.ofEpochSecond(inicio).atZone(zona).toLocalDate().equals(dia)
                    || ultimaCotacao <= 0
                    || !Instant.ofEpochSecond(ultimaCotacao).atZone(zona).toLocalDate().equals(dia)
                    || Instant.ofEpochSecond(ultimaCotacao).isAfter(clock.instant().plusSeconds(300))
                    || clock.instant().isBefore(Instant.ofEpochSecond(limiteFechamento).plusSeconds(900)))) {
                continue;
            }
            BigDecimal preco = decimal(precos.path(i));
            if (ValidadorPreco.valido(preco, 4, 15)) {
                return new FechamentoDomain(codigoLocal(texto(meta, "symbol")), preco, dia, moeda,
                    bolsa, "Yahoo Finance (fechamento reportado, campo close; pode refletir desdobramentos)", unidade(meta));
            }
        }
        return null;
    }

    private JsonNode chart(String codigo, String range) {
        JsonNode response = client.get().uri(b -> b.path("/v8/finance/chart/{symbol}")
                .queryParam("range", range).queryParam("interval", "1d").queryParam("includePrePost", false)
                .build(simbolo(codigo))).retrieve().body(JsonNode.class);
        return resultadoChart(codigo, response);
    }

    private JsonNode chart(String codigo, LocalDate data) {
        if (data == null) {
            return chart(codigo, "1mo");
        }
        // Limites UTC amplos para incluir a sessão solicitada em qualquer fuso da bolsa.
        long inicio = data.minusDays(1).atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        long fim = data.plusDays(2).atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        JsonNode response = client.get().uri(b -> b.path("/v8/finance/chart/{symbol}")
                .queryParam("period1", inicio).queryParam("period2", fim).queryParam("interval", "1d")
                .queryParam("includePrePost", false).build(simbolo(codigo))).retrieve().body(JsonNode.class);
        return resultadoChart(codigo, response);
    }

    private static JsonNode resultadoChart(String codigo, JsonNode response) {
        if (response == null || !response.path("chart").path("error").isNull()
                || !response.path("chart").path("result").isArray()
                || response.path("chart").path("result").isEmpty()) {
            throw indisponivel(codigo);
        }
        return response.path("chart").path("result").path(0);
    }

    private static ZoneId zona(String codigo, String fuso) {
        try {
            return ZoneId.of(fuso);
        } catch (DateTimeException exception) {
            throw indisponivel(codigo);
        }
    }

    private static void validarSimbolo(String codigo, JsonNode meta) {
        if (!simbolo(codigo).equalsIgnoreCase(texto(meta, "symbol"))) {
            throw indisponivel(codigo);
        }
    }

    private static BigDecimal decimal(JsonNode node) {
        return node.isNumber() ? node.decimalValue().setScale(4, RoundingMode.HALF_UP).stripTrailingZeros() : null;
    }

    private static String unidade(JsonNode meta) {
        return "INDEX".equals(texto(meta, "instrumentType")) ? "PONTOS" : "MOEDA";
    }

    static String simbolo(String codigo) {
        String normalizado = codigo.toUpperCase(Locale.ROOT);
        return normalizado.matches("[A-Z][A-Z0-9]{3}[0-9]{1,2}F?") ? normalizado + ".SA" : normalizado;
    }

    static String codigoLocal(String codigo) {
        return codigo != null && codigo.endsWith(".SA") && codigo.substring(0, codigo.length() - 3)
                .matches("[A-Z][A-Z0-9]{3}[0-9]{1,2}F?") ? codigo.substring(0, codigo.length() - 3) : codigo;
    }

    private static String texto(JsonNode node, String field) {
        JsonNode valor = node.path(field);
        return valor.isString() && !valor.asText().isBlank() ? valor.asText() : null;
    }

    private static ResourceNotFoundException indisponivel(String codigo) {
        return new ResourceNotFoundException("Dados de mercado indisponíveis para " + codigo);
    }
}
