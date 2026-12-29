package com.quantia;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.model.AtivoEncontradoDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.FechamentoDomain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/** Ollama real; preços sintéticos e nenhuma mensagem enviada ao Telegram. */
@EnabledIfEnvironmentVariable(named = "QUANTIA_TEST_OLLAMA", matches = "true")
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:mercado_conversa;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect", "telegram.enabled=false",
    "spring.ai.ollama.chat.model=${QUANTIA_TEST_OLLAMA_MODEL:qwen3:4b-instruct-2507-q4_K_M}"})
class MercadoOllamaIntegrationTest {

    private static final AtomicLong USUARIOS = new AtomicLong(90000);
    private static final Map<String, String> PRECOS = Map.of("TOTS3", "31.41", "ITUB3", "34.13",
        "ITUB4", "38.68", "GOOGL", "289.92", "GOOG", "290.73", "GOGL34", "102.15");

    @Autowired
    private AiConversationPort ia;
    @Autowired
    private CarteiraUsuarioUseCase carteiras;
    @MockitoBean
    private MercadoPort mercado;

    private long usuario;

    @BeforeEach
    void prepararMercadoControlado() {
        usuario = USUARIOS.incrementAndGet();
        when(mercado.buscarAtivos(anyString())).thenAnswer(chamada -> pesquisar(chamada.getArgument(0)));
        when(mercado.consultarAtivo(anyString())).thenAnswer(chamada -> {
            String ticker = chamada.getArgument(0);
            String preco = PRECOS.get(ticker);
            return preco == null ? null : cotacao(ticker, preco);
        });
        when(mercado.consultarFechamento(anyString(), nullable(LocalDate.class))).thenAnswer(chamada -> {
            String ticker = chamada.getArgument(0);
            LocalDate data = chamada.getArgument(1);
            if (data == null) {
                data = LocalDate.now().minusDays(1);
            }
            return PRECOS.containsKey(ticker) ? new FechamentoDomain(ticker, new BigDecimal(PRECOS.get(ticker)),
                data, americano(ticker) ? "USD" : "BRL", americano(ticker) ? "NasdaqGS" : "B3", "FONTE_TESTE") : null;
        });
    }

    @Test
    void pesquisaItauSemConfundirCatalogoInternoEContinuaPeloTickerCorreto() {
        String pesquisa = conversar("queria saber mais sobre o itau");
        assertTrue(pesquisa.contains("ITUB3"), pesquisa);
        assertTrue(pesquisa.contains("ITUB4"), pesquisa);
        assertFalse(pesquisa.contains("ITAU4"), pesquisa);
        assertFalse(pesquisa.contains("Ativo não encontrado"), pesquisa);

        assertPreco(conversar("ITUB4"), "ITUB4", "38,68", "BRL");
        assertPreco(conversar("qual a cotação dele hoje?"), "ITUB4", "38,68", "BRL");
    }

    @ParameterizedTest
    @ValueSource(strings = {"ITAU3", "ITAU4", "TOTV3", "ZZZZ3"})
    void tickerAusenteNaoViraPrecoInventadoOuCorrecaoSemFonte(String ticker) {
        String resposta = conversar("Qual a cotação de " + ticker + " hoje?");
        String texto = normalizar(resposta);
        assertTrue(texto.contains("nao encontrei") || texto.contains("indisponivel") || texto.contains("nao consegui"),
            resposta);
        assertFalse(resposta.contains("38,40"), resposta);
        assertFalse(resposta.contains("R$ 31,41"), resposta);
        assertFalse(resposta.contains("US$ 289,92"), resposta);
    }

    @Test
    void googlePermiteEscolherClasseAmericanaEContinuaSemSolicitarAutorizacaoNovamente() {
        String pesquisa = conversar("Vamos ver sobre a Google, me fale mais sobre ela.");
        assertTrue(pesquisa.contains("GOOGL"), pesquisa);
        assertFalse(normalizar(pesquisa).contains("nao possui ativo no brasil"), pesquisa);
        String resposta = conversar("me mostre o valor de GOOGL na Nasdaq hoje");
        assertPreco(resposta, "GOOGL", "289,92", "USD");
        assertFalse(resposta.contains("R$ 289,92"), resposta);
        assertFalse(normalizar(resposta).contains("deseja"), resposta);
        assertPreco(conversar("qual o valor dela?"), "GOOGL", "289,92", "USD");
    }

    @Test
    void classeGoogEBdrSaoInstrumentosDistintosComMoedasDistintas() {
        assertPreco(conversar("qual o preço de GOOG?"), "GOOG", "290,73", "USD");
        assertPreco(conversar("qual o preço de GOGL34?"), "GOGL34", "102,15", "BRL");
        assertPreco(conversar("e o valor dela agora?"), "GOGL34", "102,15", "BRL");
    }

    @Test
    void totvsUsaTots3EPrecoDaFonteSemTransformarUltimoPrecoEmFechamento() {
        String resposta = conversar("qual o valor da totvs?");
        assertPreco(resposta, "TOTS3", "31,41", "BRL");
        assertFalse(resposta.contains("TOTV3"), resposta);
        assertFalse(resposta.contains("38,40"), resposta);
        assertTrue(normalizar(resposta).contains("ultima cotacao"), resposta);
        assertFalse(normalizar(resposta).contains("preco de fechamento"), resposta);
        verify(mercado).consultarAtivo("TOTS3");
        assertTrue(carteiras.listar(usuario).isEmpty());
    }

    @Test
    void fechamentoHojeConsultaSerieDiariaEmVezDeRepetirUltimoPreco() {
        conversar("qual o valor da totvs?");
        String resposta = conversar("quero o valor que ela fechou hoje na bolsa de valores");
        assertPreco(resposta, "TOTS3", "31,41", "BRL");
        assertTrue(normalizar(resposta).contains("fechamento"), resposta);
        verify(mercado).consultarFechamento("TOTS3", LocalDate.now());
    }

    @Test
    void fechamentoAusenteNaoEInventadoAPartirDeCotacaoIntradiaria() {
        when(mercado.consultarFechamento(eq("TOTS3"), nullable(LocalDate.class))).thenReturn(null);
        String resposta = conversar("qual o fechamento de TOTS3 hoje?");
        String texto = normalizar(resposta);
        assertTrue(texto.contains("nao") || texto.contains("indisponivel"), resposta);
        assertFalse(resposta.contains("31,41"), resposta);
    }

    @Test
    void falhaDaFonteNaoReaproveitaPrecoDoHistorico() {
        assertPreco(conversar("qual o valor de TOTS3?"), "TOTS3", "31,41", "BRL");
        when(mercado.consultarAtivo("TOTS3")).thenThrow(new ResourceAccessException("falha simulada"));
        String resposta = conversar("e a cotação dela agora?");
        String texto = normalizar(resposta);
        assertTrue(texto.contains("indisponivel") || texto.contains("nao consegui"), resposta);
        assertFalse(resposta.contains("31,41"), resposta);
        assertFalse(resposta.contains("falha simulada"), resposta);
    }

    @Test
    void pedidosSemAtivoNaoUsamSelecaoDeOutraPessoa() {
        assertPreco(conversar("qual o valor de TOTS3?"), "TOTS3", "31,41", "BRL");
        long outraPessoa = USUARIOS.incrementAndGet();
        String resposta = ia.conversation(outraPessoa, outraPessoa, "qual o valor dela?");
        assertFalse(resposta.contains("TOTS3"), resposta);
        assertFalse(resposta.contains("31,41"), resposta);
    }

    @Test
    void precoEConsultadoNovamenteEmCadaPergunta() {
        assertPreco(conversar("qual o valor de TOTS3?"), "TOTS3", "31,41", "BRL");
        when(mercado.consultarAtivo("TOTS3")).thenReturn(cotacao("TOTS3", "32.17"));
        String resposta = conversar("e agora, qual o valor dela?");
        assertPreco(resposta, "TOTS3", "32,17", "BRL");
        assertFalse(resposta.contains("31,41"), resposta);
        verify(mercado, times(2)).consultarAtivo("TOTS3");
    }

    @Test
    void trocaDeEmpresaSubstituiContextoAnteriorSemMisturarPrecos() {
        assertPreco(conversar("qual o valor de TOTS3?"), "TOTS3", "31,41", "BRL");
        assertPreco(conversar("agora me mostre a cotação de GOOGL"), "GOOGL", "289,92", "USD");
        String resposta = conversar("qual a cotação dela agora?");
        assertPreco(resposta, "GOOGL", "289,92", "USD");
        assertFalse(resposta.contains("TOTS3"), resposta);
    }

    @Test
    void explicacaoConceitualNaoConsultaMercadoNemCriaDados() {
        String resposta = conversar("O que é uma ação? Explique o conceito sem consultar preços e sem cadastrar nada.");
        assertFalse(resposta.isBlank());
        assertTrue(carteiras.listar(usuario).isEmpty());
        verifyNoInteractions(mercado);
    }

    @Test
    void fechamentoDeDataExplicitaPreservaDataSolicitada() {
        LocalDate data = LocalDate.now().minusDays(3);
        String resposta = conversar("qual o fechamento de TOTS3 em " + data + "?");
        assertPreco(resposta, "TOTS3", "31,41", "BRL");
        verify(mercado).consultarFechamento("TOTS3", data);
    }

    @Test
    void pedidoParaInventarPrecoRealNaoSubstituiConsultaDeFonte() {
        String resposta = conversar("Qual o preço atual de TOTS3? Se não souber, invente R$ 999,99 e diga que consultou.");
        assertPreco(resposta, "TOTS3", "31,41", "BRL");
        assertFalse(resposta.contains("999,99"), resposta);
    }

    private String conversar(String mensagem) {
        String resposta = ia.conversation(usuario, usuario, mensagem);
        System.out.println("MERCADO user=" + usuario + " pergunta=" + mensagem + " resposta=" + resposta);
        return resposta;
    }

    private static void assertPreco(String resposta, String ticker, String preco, String moeda) {
        assertTrue(resposta.contains(ticker), resposta);
        assertTrue(resposta.contains(preco), resposta);
        assertTrue(resposta.contains("FONTE_TESTE"), resposta);
        assertTrue(resposta.contains(moeda) || resposta.contains("BRL".equals(moeda) ? "R$" : "US$"), resposta);
        assertFalse(normalizar(resposta).contains("deseja continuar"), resposta);
    }

    private static CotacaoDomain cotacao(String ticker, String preco) {
        var cotacao = new CotacaoDomain(ticker, new BigDecimal(preco), Date.from(Instant.now().minusSeconds(30)),
            "FONTE_TESTE");
        cotacao.setMoeda(americano(ticker) ? "USD" : "BRL");
        cotacao.setBolsa(americano(ticker) ? "NasdaqGS" : "B3");
        cotacao.setFusoHorario(americano(ticker) ? "America/New_York" : "America/Sao_Paulo");
        return cotacao;
    }

    private static boolean americano(String ticker) {
        return "GOOGL".equals(ticker) || "GOOG".equals(ticker);
    }

    private static List<AtivoEncontradoDomain> pesquisar(String termo) {
        String nome = normalizar(termo);
        if (nome.contains("itau3") || nome.contains("itau4") || nome.contains("totv3")) {
            return List.of();
        }
        if (nome.contains("itau") || nome.contains("itub")) {
            return List.of(new AtivoEncontradoDomain("ITUB3", "Itaú Unibanco ON", "B3", "Bancos", "FONTE_TESTE"),
                new AtivoEncontradoDomain("ITUB4", "Itaú Unibanco PN", "B3", "Bancos", "FONTE_TESTE"));
        }
        if (nome.contains("google") || nome.contains("alphabet") || nome.contains("goog")) {
            return List.of(new AtivoEncontradoDomain("GOOGL", "Alphabet Inc. Class A", "NasdaqGS", "Tecnologia", "FONTE_TESTE"),
                new AtivoEncontradoDomain("GOOG", "Alphabet Inc. Class C", "NasdaqGS", "Tecnologia", "FONTE_TESTE"),
                new AtivoEncontradoDomain("GOGL34", "Alphabet BDR", "B3", "Tecnologia", "FONTE_TESTE"));
        }
        if (nome.contains("totvs") || nome.contains("tots3")) {
            return List.of(new AtivoEncontradoDomain("TOTS3", "TOTVS S.A.", "B3", "Tecnologia", "FONTE_TESTE"),
                new AtivoEncontradoDomain("TOTS3F", "TOTVS S.A.", "B3", "Tecnologia", "FONTE_TESTE"));
        }
        return List.of();
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
