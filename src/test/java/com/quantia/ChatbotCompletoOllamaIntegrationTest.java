package com.quantia;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
import java.util.concurrent.atomic.AtomicReference;

/**
 * Usa Ollama real e persistência H2. Cotação e resposta da API Telegram são
 * controladas.
 */
@EnabledIfEnvironmentVariable(named = "QUANTIA_TEST_OLLAMA", matches = "true")
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:chatbot_completo;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.ai.ollama.chat.model=${QUANTIA_TEST_OLLAMA_MODEL:quantia-qwen3:fast}", "telegram.enabled=true",
    "telegram.secret=100000:teste-isolado", "quantia.alertas.intervalo-ms=3600000",
    "quantia.notificacoes.intervalo-ms=3600000"})
class ChatbotCompletoOllamaIntegrationTest {
    private static final AtomicLong USUARIOS = new AtomicLong(70000);

    @Autowired
    private ChatbotUseCase chatbot;
    @Autowired
    private UsuarioTelegramUseCase usuarios;
    @Autowired
    private AtivoMercadoUseCase ativos;
    @Autowired
    private CarteiraUsuarioUseCase carteiras;
    @Autowired
    private AlertaUsuarioUseCase alertas;
    @Autowired
    private NotificadorAlertas notificador;
    @Autowired
    private DespachanteNotificacoes despachante;
    @Autowired
    private NotificacaoAlertaRepository notificacoes;

    @MockitoBean
    private TelegramBot telegram;
    @MockitoBean
    private MercadoPort mercado;

    private final AtomicReference<SendMessage> mensagemEnviada = new AtomicReference<>();
    private Long telegramId;
    private Long usuarioId;

    @BeforeEach
    void prepararUsuarioEEntregaControlada() {
        telegramId = USUARIOS.incrementAndGet();
        usuarioId = usuarios.obterOuCriar(telegramId, telegramId).getIdUsuario();
        var resposta = mock(SendResponse.class);
        when(resposta.isOk()).thenReturn(true);
        when(telegram.execute(any(SendMessage.class))).thenAnswer(invocation -> {
            assertFalse(TransactionSynchronizationManager.isActualTransactionActive());
            mensagemEnviada.set(invocation.getArgument(0));
            return resposta;
        });
    }

    @ParameterizedTest
    @CsvSource({"TEST9, ACAO", "TSTF11, FII"})
    void cadastraAcaoEFundoImobiliarioPelaConversa(String ticket, TipoVariavelEnum tipo) {
        String resposta = conversar("Cadastre o ativo " + ticket + " com nome Ativo Teste e tipo " + tipo + ".");
        var salvo = ativos.buscar(ticket);
        assertEquals(ticket, salvo.getTicket(), resposta);
        assertEquals(tipo, salvo.getTipo(), resposta);
    }

    @Test
    void salvaCarteiraEPosicoesDeAcaoEFiiPelaConversa() {
        cadastrar("CASA4", TipoVariavelEnum.ACAO);
        cadastrar("CASF11", TipoVariavelEnum.FII);
        String criacao = conversar("Crie uma carteira chamada Revisao.");
        var lista = carteiras.listarResumo(usuarioId);
        assertEquals(1, lista.size(), criacao);
        Long carteiraId = lista.getFirst().getId();

        String compraAcao =
                conversar("Registre uma compra de 3 CASA4 por R$ 25,50 cada na carteira de ID " + carteiraId + ".");
        var primeira = carteiras.consultarPosicoes(usuarioId, carteiraId);
        assertEquals(1, primeira.posicoes().size(), compraAcao);
        assertEquals(0, new BigDecimal("3").compareTo(primeira.posicoes().getFirst().quantidade()), compraAcao);

        String compraFii =
                conversar("Registre uma compra de 4 CASF11 por R$ 100,00 cada na carteira de ID " + carteiraId + ".");
        var posicoes = carteiras.consultarPosicoes(usuarioId, carteiraId);
        assertEquals(2, posicoes.posicoes().size(), compraFii);
        assertTrue(posicoes.posicoes().stream().anyMatch(
            p -> p.ticket().equals("CASF11") && p.quantidade().compareTo(new BigDecimal("4")) == 0), compraFii);

        String consulta = conversar("Mostre a carteira de ID " + carteiraId + ".");
        assertTrue(consulta.contains("CASA4"), consulta);
        assertTrue(consulta.contains("CASF11"), consulta);
    }

    @Test
    void criaConsultaEDisparaAlertaDeFiiUmaVez() {
        cadastrar("ALRT11", TipoVariavelEnum.FII);
        when(mercado.consultarAtivo("ALRT11"))
                .thenAnswer(invocation -> new CotacaoDomain("ALRT11", new BigDecimal("101"), new Date(), "TESTE"));

        String criacao = conversar("Crie um alerta para ALRT11 quando o preco for maior ou igual a R$" + " 100,00.");
        var lista = alertas.listar(usuarioId);
        assertEquals(1, lista.size(), criacao);
        var alerta = lista.getFirst();
        assertEquals(0, new BigDecimal("100").compareTo(alerta.getPrecoAlvo()), criacao);

        String consulta = conversar("Liste meus alertas.");
        assertTrue(consulta.contains("ALRT11"), consulta);
        notificador.verificar();
        notificador.verificar();
        despachante.enviarPendentes();
        despachante.enviarPendentes();

        assertEquals(StatusAlertaEnum.DISPARADO, alertas.listar(usuarioId).getFirst().getStatus());
        var enviada = notificacoes.findAll().stream()
                .filter(n -> n.getAlertaId().equals(alerta.getId())).toList();
        assertEquals(1, enviada.size());
        assertEquals(StatusNotificacaoEnum.ENVIADA, enviada.getFirst().getStatus());
        assertEquals(telegramId, enviada.getFirst().getChatId());
        verify(telegram, times(1)).execute(any(SendMessage.class));
        assertNotNull(mensagemEnviada.get());
        assertTrue(mensagemEnviada.get().getParameters().get("text").toString().contains("ALRT11"));
    }

    private String conversar(String mensagem) {
        return chatbot.execute(telegramId, telegramId, mensagem);
    }

    private void cadastrar(String ticket, TipoVariavelEnum tipo) {
        var ativo = new AtivoVariavelDomain();
        ativo.setTicket(ticket);
        ativo.setNome("Ativo de teste " + ticket);
        ativo.setTipo(tipo);
        ativos.cadastrar(ativo);
    }
}
