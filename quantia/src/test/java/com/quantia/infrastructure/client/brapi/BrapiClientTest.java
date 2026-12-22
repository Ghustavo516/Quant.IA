package com.quantia.infrastructure.client.brapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.quantia.domain.model.CotacaoDomain;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

class BrapiClientTest {

    @Test
    void reaproveitaPesquisaDeEmpresaSemArmazenarPreco() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://brapi.test/api/quote/list?search=Petrobras&limit=50"))
                .andRespond(
                        withSuccess(
                                "{\"stocks\":[{\"stock\":\"PETR4\",\"name\":\"Petrobras\"},null]}",
                                MediaType.APPLICATION_JSON));
        var client = new BrapiClient(builder, "https://brapi.test", "");
        var primeira = client.buscarAtivos("Petrobras");
        assertEquals("PETR4", primeira.getFirst().ticket());
        assertEquals(primeira, client.buscarAtivos("petrobras"));
        server.verify();
    }

    @Test
    void consultaRetornaDadosDaApiComoDominioNoUseCase() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://brapi.test/api/quote/PETR4"))
                .andExpect(header("Authorization", "Bearer token"))
                .andRespond(
                        withSuccess(
                                """
                                {"results":[{"symbol":"PETR4","shortName":"Petrobras","longName":"Petroleo Brasileiro",
                                "currency":"BRL","regularMarketPrice":35.50,"regularMarketDayHigh":36.00,
                                "regularMarketDayLow":35.00,"regularMarketDayRange":"35 - 36",
                                "regularMarketChange":0.50,"regularMarketChangePercent":1.45,
                                "regularMarketTime":"2026-11-16T12:00:00Z","marketCap":1000,
                                "regularMarketVolume":2000,"regularMarketPreviousClose":35.00,
                                "regularMarketOpen":35.10,"fiftyTwoWeekRange":"20 - 40",
                                "fiftyTwoWeekLow":20.00,"fiftyTwoWeekHigh":40.00,
                                "priceEarnings":5.00,"earningsPerShare":7.10}],
                                "requestedAt":"2026-11-16T12:01:00Z","took":12}
                                """,
                                MediaType.APPLICATION_JSON));

        BrapiClient client = new BrapiClient(builder, "https://brapi.test", "token");
        CotacaoDomain resultado = client.consultarAtivo("PETR4");

        assertEquals("PETR4", resultado.getAtivo());
        assertEquals(new BigDecimal("35.50"), resultado.getPreco());
        assertEquals(Date.from(Instant.parse("2026-11-16T12:00:00Z")), resultado.getData());
        assertEquals("BRAPI", resultado.getFonte());
        server.verify();
    }
}
