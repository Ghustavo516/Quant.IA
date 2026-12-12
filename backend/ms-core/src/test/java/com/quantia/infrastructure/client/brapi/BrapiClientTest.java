package com.quantia.infrastructure.client.brapi;

import com.quantia.application.usecase.brapi.implementation.BrapiConsultaAtivoUseCaseImpl;
import com.quantia.domain.model.BrapiAtivoDomain;
import com.quantia.domain.model.BrapiDomain;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class BrapiClientTest {

    @Test
    void reaproveitaPesquisaDeEmpresaSemArmazenarPreco() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://brapi.test/api/quote/list?search=Petrobras&limit=50"))
                .andRespond(withSuccess("{\"stocks\":[{\"stock\":\"PETR4\",\"name\":\"Petrobras\"},null]}", MediaType.APPLICATION_JSON));
        var client = new BrapiClient(builder, "https://brapi.test", "", Mappers.getMapper(BrapiMapper.class));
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
                .andRespond(withSuccess("""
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
                        """, MediaType.APPLICATION_JSON));

        BrapiClient client = new BrapiClient(builder, "https://brapi.test", "token", Mappers.getMapper(BrapiMapper.class));
        BrapiDomain resultado = new BrapiConsultaAtivoUseCaseImpl(client).consulta("PETR4");

        BrapiAtivoDomain ativo = new BrapiAtivoDomain("PETR4", "Petrobras", "Petroleo Brasileiro", "BRL",
                new BigDecimal("35.50"), new BigDecimal("36.00"), new BigDecimal("35.00"), "35 - 36",
                new BigDecimal("0.50"), new BigDecimal("1.45"), Instant.parse("2026-11-16T12:00:00Z"),
                1000L, 2000L, new BigDecimal("35.00"), new BigDecimal("35.10"), "20 - 40",
                new BigDecimal("20.00"), new BigDecimal("40.00"), new BigDecimal("5.00"), new BigDecimal("7.10"));
        assertEquals(new BrapiDomain(List.of(ativo), Instant.parse("2026-11-16T12:01:00Z"), 12L), resultado);
        server.verify();
    }
}
