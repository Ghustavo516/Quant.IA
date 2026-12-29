package com.quantia;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.application.usecase.cotacao.implementation.CotacaoMercadoUseCaseImpl;
import com.quantia.entrypoint.ai.tools.CotacaoMercadoTools;
import com.quantia.infrastructure.client.brapi.BrapiClient;
import com.quantia.infrastructure.client.mercado.MercadoClient;
import com.quantia.infrastructure.client.mercado.YahooFinanceClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/** Verificação opt-in de interoperabilidade com fontes reais, sem Telegram nem banco de produção. */
@EnabledIfEnvironmentVariable(named = "QUANTIA_TEST_MERCADO_LIVE", matches = "true")
class MercadoProvedoresIntegrationTest {
    @Test
    void consultaBrasilExteriorEBdrComMoedaDataFonteEFechamentoVerificados() {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(20));
        var builder = RestClient.builder().requestFactory(factory);
        var mercado = new MercadoClient(new BrapiClient(builder.clone(), "https://brapi.dev", ""),
            new YahooFinanceClient(builder.clone(), "https://query1.finance.yahoo.com"));
        var useCase = new CotacaoMercadoUseCaseImpl(mercado, mock(CotacaoMercadoGateway.class));
        var tools = new CotacaoMercadoTools(useCase, mercado);
        for (String nome : List.of("itau", "totvs", "google")) {
            var ativos = mercado.buscarAtivos(nome);
            assertFalse(ativos.isEmpty(), nome);
            assertTrue(ativos.stream().allMatch(a -> a.ticket() != null && a.nome() != null && a.fonte() != null));
            System.out.println("LIVE pesquisa=" + nome + " ativos=" + ativos);
        }
        for (String codigo : List.of("ITUB4", "TOTS3", "GOOGL", "GOGL34", "TOTS3.SA")) {
            var cotacao = useCase.consultarCotacao(codigo);
            assertEquals(codigo.replace(".SA", ""), cotacao.getAtivo());
            assertEquals(codigo.equals("GOOGL") ? "USD" : "BRL", cotacao.getMoeda());
            assertNotNull(cotacao.getData());
            assertNotNull(cotacao.getFonte());
            assertNotNull(cotacao.getBolsa());
            System.out.println("LIVE " + tools.consultarComContexto(cotacao.getAtivo(), null));
        }
        var fechamento = mercado.consultarFechamento("TOTS3", null);
        assertNotNull(fechamento);
        assertFalse(fechamento.data().isAfter(LocalDate.now(ZoneId.of("America/Sao_Paulo"))));
        assertEquals("BRL", fechamento.moeda());
        System.out.println("LIVE " + fechamento);
        String ausente = tools.consultarComContexto("ZZZZ999999", null);
        assertFalse(ausente.contains("R$"), ausente);
    }
}
