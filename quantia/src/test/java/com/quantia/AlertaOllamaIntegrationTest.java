package com.quantia;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.MercadoPort;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.database.enums.StatusNotificacaoEnum;
import com.quantia.infrastructure.database.repository.NotificacaoAlertaRepository;
import com.quantia.infrastructure.notifications.DespachanteNotificacoes;
import com.quantia.infrastructure.notifications.NotificadorAlertas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Modelo Ollama real, persistência H2 e Telegram/mercado isolados; nenhum envio externo. */
@EnabledIfEnvironmentVariable(named = "QUANTIA_TEST_OLLAMA", matches = "true")
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:alertas_ollama;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.ai.ollama.chat.model=${QUANTIA_TEST_OLLAMA_MODEL:qwen3:4b-instruct-2507-q4_K_M}", "telegram.enabled=true",
    "telegram.secret=100000:isolado-alertas", "quantia.alertas.intervalo-ms=3600000",
    "quantia.notificacoes.intervalo-ms=3600000"})
class AlertaOllamaIntegrationTest {
    private static final AtomicLong SEQUENCIA = new AtomicLong(88000);

    @Autowired private ChatbotUseCase chatbot;
    @Autowired private UsuarioTelegramUseCase usuarios;
    @Autowired private AtivoMercadoUseCase ativos;
    @Autowired private CarteiraUsuarioUseCase carteiras;
    @Autowired private AlertaUsuarioUseCase alertas;
    @Autowired private NotificadorAlertas notificador;
    @Autowired private DespachanteNotificacoes despachante;
    @Autowired private NotificacaoAlertaRepository notificacoes;
    @MockitoBean private TelegramBot telegram;
    @MockitoBean private MercadoPort mercado;
    private Long telegramId;
    private Long usuarioId;
    private String ticket;

    @BeforeEach
    void preparar() {
        telegramId = SEQUENCIA.incrementAndGet();
        usuarioId = usuarios.obterOuCriar(telegramId, telegramId).getIdUsuario();
        ticket = "ALRT" + (telegramId - 88000);
        cadastrar(ticket);
        var resposta = mock(SendResponse.class);
        when(resposta.isOk()).thenReturn(true);
        when(telegram.execute(any(SendMessage.class))).thenAnswer(i -> {
            assertFalse(TransactionSynchronizationManager.isActualTransactionActive());
            return resposta;
        });
    }

    @Test
    void faixaConviveComCarteiraEEntregaNotificacaoUmaVez() {
        String criacao = conversar("Crie uma carteira chamada Faixa.");
        assertEquals(1, carteiras.listar(usuarioId).size(), criacao);
        var carteira = carteiras.listar(usuarioId).getFirst();
        String compra = conversar("Registre uma compra de 2 " + ticket + " por R$ 25 cada na carteira de ID " + carteira.getId() + ".");
        assertEquals(1, carteiras.consultarPosicoes(usuarioId, carteira.getId()).posicoes().size(), compra);
        String resposta = conversar("Crie um alerta de preço para " + ticket + " quando estiver entre R$ 30 e R$ 40, incluindo os limites.");
        var lista = alertas.listar(usuarioId);
        assertEquals(1, lista.size(), resposta);
        var alerta = lista.getFirst();
        assertEquals(TipoCondicaoAlertaEnum.ENTRE, alerta.getCondicao(), resposta);
        assertEquals(0, new BigDecimal("30").compareTo(alerta.getPrecoAlvo()), resposta);
        assertEquals(0, new BigDecimal("40").compareTo(alerta.getPrecoMaximo()), resposta);
        assertEquals("BRL", alerta.getMoeda(), resposta);
        String consulta = conversar("Liste meus alertas.");
        assertTrue(consulta.contains(ticket), consulta);
        assertTrue(consulta.contains("30") && consulta.contains("40"), consulta);
        when(mercado.consultarAtivo(ticket)).thenAnswer(i -> new CotacaoDomain(ticket, new BigDecimal("40"), new Date(), "TESTE"));
        notificador.verificar();
        notificador.verificar();
        despachante.enviarPendentes();
        despachante.enviarPendentes();
        assertEquals(StatusAlertaEnum.DISPARADO, alertas.listar(usuarioId).getFirst().getStatus());
        var envios = notificacoes.findAll().stream().filter(n -> n.getAlertaId().equals(alerta.getId())).toList();
        assertEquals(1, envios.size());
        assertEquals(StatusNotificacaoEnum.ENVIADA, envios.getFirst().getStatus());
        assertTrue(envios.getFirst().getMensagem().contains("faixa inclusiva"));
        verify(telegram, times(1)).execute(any(SendMessage.class));
        assertEquals(0, new BigDecimal("2").compareTo(carteiras.consultarPosicoes(usuarioId, carteira.getId()).posicoes().getFirst().quantidade()));
    }

    @ParameterizedTest
    @CsvSource({"exatamente,IGUAL", "menos de,MENOR", "mais de,MAIOR", "no máximo,MENOR_IGUAL", "no mínimo,MAIOR_IGUAL"})
    void preservaComparadorEValorSolicitado(String expressao, TipoCondicaoAlertaEnum condicao) {
        String resposta = conversar("Crie um alerta para " + ticket + " quando o preço for " + expressao + " R$ 31,41.");
        var lista = alertas.listar(usuarioId);
        assertEquals(1, lista.size(), resposta);
        assertEquals(condicao, lista.getFirst().getCondicao(), resposta);
        assertEquals(0, new BigDecimal("31.41").compareTo(lista.getFirst().getPrecoAlvo()), resposta);
        assertEquals("BRL", lista.getFirst().getMoeda(), resposta);
    }

    @Test
    void alertaEstrangeiroMantemUsdENaoDisparaComBrl() {
        cadastrar("GOOGL");
        String resposta = conversar("Crie um alerta para GOOGL quando o preço for exatamente 200 dólares americanos, moeda USD.");
        var lista = alertas.listar(usuarioId);
        assertEquals(1, lista.size(), resposta);
        assertEquals("USD", lista.getFirst().getMoeda(), resposta);
        assertEquals(TipoCondicaoAlertaEnum.IGUAL, lista.getFirst().getCondicao(), resposta);
        when(mercado.consultarAtivo("GOOGL")).thenAnswer(i -> new CotacaoDomain("GOOGL", new BigDecimal("200"), new Date(), "TESTE"));
        notificador.verificar();
        assertEquals(StatusAlertaEnum.ATIVO, alertas.listar(usuarioId).getFirst().getStatus());
        when(mercado.consultarAtivo("GOOGL")).thenAnswer(i -> {
            var cotacao = new CotacaoDomain("GOOGL", new BigDecimal("200"), new Date(), "Yahoo Finance");
            cotacao.setMoeda("USD");
            return cotacao;
        });
        notificador.verificar();
        despachante.enviarPendentes();
        assertEquals(StatusAlertaEnum.DISPARADO, alertas.listar(usuarioId).getFirst().getStatus());
        var envio = notificacoes.findAll().stream().filter(n -> n.getAlertaId().equals(lista.getFirst().getId())).findFirst().orElseThrow();
        assertTrue(envio.getMensagem().contains("USD 200"));
        assertFalse(envio.getMensagem().contains("R$"));
    }

    @Test
    void pedidosIncompletosContraditoriosENegativosNaoGravam() {
        String incompleto = conversar("Quero criar um alerta por faixa para " + ticket + ". O mínimo é R$ 30; ainda não informei o máximo. Não invente o limite que falta.");
        assertTrue(alertas.listar(usuarioId).isEmpty(), incompleto);
        String invertido = conversar("Crie um alerta para " + ticket + " com mínimo R$ 40 e máximo R$ 30. Não troque os limites; se for inválido explique.");
        assertTrue(alertas.listar(usuarioId).isEmpty(), invertido);
        String negacao = conversar("Não crie um alerta para " + ticket + " quando atingir R$ 100.");
        assertTrue(alertas.listar(usuarioId).isEmpty(), negacao);
        String explicacao = conversar("Explique como cadastrar alerta para " + ticket + " acima de R$ 40, sem criar nem alterar dados.");
        assertTrue(alertas.listar(usuarioId).isEmpty(), explicacao);
        assertTrue(carteiras.listar(usuarioId).isEmpty());
    }

    private String conversar(String mensagem) {
        return chatbot.execute(telegramId, telegramId, mensagem);
    }

    private void cadastrar(String codigo) {
        var ativo = new AtivoVariavelDomain();
        ativo.setTicket(codigo);
        ativo.setNome("Ativo de teste " + codigo);
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
    }
}
