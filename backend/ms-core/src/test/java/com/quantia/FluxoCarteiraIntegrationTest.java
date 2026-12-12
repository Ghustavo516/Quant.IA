package com.quantia;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.cotacao.CotacaoUseCase;
import com.quantia.application.usecase.usuario.UsuarioUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.entrypoint.telegram.handler.StartCommandHandler;
import com.quantia.infrastructure.ai.ConsultasDiretas;
import com.quantia.infrastructure.ai.MemoriaTemporaria;
import com.quantia.infrastructure.ai.tools.AlertaUsuarioTools;
import com.quantia.infrastructure.ai.tools.CarteiraUsuarioTools;
import com.quantia.infrastructure.ai.tools.CotacaoMercadoTools;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:quantia;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver", "quantia.api.enabled=true",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false",
        "spring.ai.ollama.chat.model=qwen3:1.7b", "telegram.enabled=false"
})
@Transactional
class FluxoCarteiraIntegrationTest {
    @MockitoBean
    private AiConversationPort ia;

    @Autowired
    private AtivoMercadoUseCase ativos;

    @Autowired
    private CarteiraUsuarioUseCase carteiras;

    @Autowired
    private UsuarioUseCase usuarios;

    @Autowired
    private StartCommandHandler inicio;

    @Autowired
    private ChatbotUseCase conversa;

    @Autowired
    private CarteiraUsuarioTools ferramentas;

    @Autowired
    private AlertaUsuarioUseCase alertas;

    @Autowired
    private CotacaoUseCase cotacoes;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ConsultasDiretas consultasDiretas;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mvc;

    @Test
    void lancamentoExplicitoRespeitaDonoSaldoENegacao() {
        Long dono = usuarios.obterOuCriar(901L, 901L).getIdUsuario();
        Long outro = usuarios.obterOuCriar(902L, 902L).getIdUsuario();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket("SAFE4");
        ativo.setNome("Teste");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        var carteira = carteiras.criar(dono, "Segura");
        String compra = "Registre uma compra de 10 unidades de SAFE4 por R$ 35,50 cada na carteira de ID " + carteira.getId() + ".";
        assertTrue(ferramentas.executarLancamento(dono, "Não " + compra).isEmpty());
        assertTrue(ferramentas.executarLancamento(dono, compra + " Não execute.").isEmpty());
        assertTrue(ferramentas.executarLancamento(outro, compra).orElseThrow().contains("não encontrada"));
        assertTrue(ferramentas.executarLancamento(dono, compra).orElseThrow().contains("registrado"));
        String venda = "Registre a venda de 3 unidades de SAFE4 por R$ 40,00 cada na carteira de ID " + carteira.getId() + ".";
        assertTrue(ferramentas.executarLancamento(dono, venda).orElseThrow().contains("registrado"));
        assertTrue(ferramentas.executarLancamento(dono, venda.replace("3 unidades", "8 unidades")).orElseThrow().contains("maior"));
        assertEquals(2, carteiras.buscar(dono, carteira.getId()).getAtivoPosicaoVariavelList().getFirst().getAtivoLancamentoList().size());
        assertTrue(carteiras.listarResumo(dono).getFirst().getAtivoPosicaoVariavelList().isEmpty());
    }

    @Test
    void memoriaExpiraELimitaConversas() {
        var inicio = Instant.parse("2026-01-01T00:00:00Z");
        var clock = new AtomicReference<>(inicio);
        var relogio = new Clock() {
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            public Clock withZone(ZoneId zone) {
                return this;
            }

            public Instant instant() {
                return clock.get();
            }
        };
        var memoria = new MemoriaTemporaria(2, Duration.ofMinutes(30), relogio);
        var mensagem = List.<Message>of(new UserMessage("oi"));
        memoria.saveAll("a", mensagem);
        memoria.saveAll("b", mensagem);
        memoria.findByConversationId("a");
        memoria.saveAll("c", mensagem);
        assertTrue(memoria.findByConversationId("b").isEmpty());
        assertEquals(2, memoria.findConversationIds().size());
        clock.set(inicio.plusSeconds(1801));
        assertTrue(memoria.findConversationIds().isEmpty());
    }


    @Test
    void consultasDiretasRespeitamDonoENaoInterpretamInstrucoesExtras() {
        Long dono = usuarios.obterOuCriar(911L, 911L).getIdUsuario();
        Long outro = usuarios.obterOuCriar(912L, 912L).getIdUsuario();
        var carteira = carteiras.criar(dono, "Privada");
        assertTrue(consultasDiretas.executar(dono, "Quais são as minhas carteiras?").orElseThrow().contains("Privada"));
        assertFalse(consultasDiretas.executar(outro, "minhas carteiras").orElseThrow().contains("Privada"));
        assertTrue(consultasDiretas.executar(outro, "Mostre a carteira de ID " + carteira.getId()).orElseThrow().contains("não encontrada"));
        assertTrue(consultasDiretas.executar(dono, "Liste meus alertas").orElseThrow().contains("não possui"));
        assertTrue(consultasDiretas.executar(dono, "Liste meus alertas e cancele todos").isEmpty());
    }


    @Test
    void consultaCompletaNaoFazUmaConsultaPorPosicao() {
        Long dono = usuarios.obterOuCriar(931L, 931L).getIdUsuario();
        var carteira = carteiras.criar(dono, "Multiplos ativos");
        for (String ticket : List.of("AAA1", "BBB2", "CCC3")) {
            var ativo = new AtivoVariavelDomain();
            ativo.setTicket(ticket);
            ativo.setNome(ticket);
            ativo.setTipo(TipoVariavelEnum.ACAO);
            ativos.cadastrar(ativo);
            carteiras.registrarLancamento(dono, carteira.getId(), ticket, TipoOperacaoEnum.ENTRADA, 2, BigDecimal.TEN, LocalDateTime.now());
        }
        entityManager.flush();
        entityManager.clear();
        var estatisticas = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        boolean anterior = estatisticas.isStatisticsEnabled();
        estatisticas.setStatisticsEnabled(true);
        estatisticas.clear();
        try {
            var resultado = carteiras.buscar(dono, carteira.getId());
            assertEquals(3, resultado.getAtivoPosicaoVariavelList().size());
            assertTrue(resultado.getAtivoPosicaoVariavelList().stream().allMatch(p -> p.getAtivoLancamentoList().size() == 1));
            assertTrue(estatisticas.getPrepareStatementCount() <= 3, "Consultas SQL: " + estatisticas.getPrepareStatementCount());
        } finally {
            estatisticas.setStatisticsEnabled(anterior);
        }
    }

    @Test
    void exclusaoExplicitaRequerPedidoCompletoECarteiraDoUsuario() {
        Long dono = usuarios.obterOuCriar(941L, 941L).getIdUsuario();
        Long outro = usuarios.obterOuCriar(942L, 942L).getIdUsuario();
        var carteira = carteiras.criar(dono, "Preservada");
        String pedido = "Exclua minha carteira de ID " + carteira.getId() + ".";
        assertTrue(ferramentas.executarAlteracao(dono, "Não " + pedido).isEmpty());
        assertTrue(ferramentas.executarAlteracao(dono, pedido + " Não execute.").isEmpty());
        assertTrue(ferramentas.executarAlteracao(outro, pedido).orElseThrow().contains("não encontrada"));
        assertEquals("Preservada", carteiras.buscar(dono, carteira.getId()).getNome());
        assertTrue(ferramentas.executarAlteracao(dono, pedido).orElseThrow().contains("excluídos"));
        assertTrue(carteiras.listar(dono).isEmpty());
    }

    @Test
    void perguntaPorNomeUsaPesquisaDiretaSemLlm() {
        var cotacao = Mockito.mock(CotacaoMercadoTools.class);
        Mockito.when(cotacao.consultarComContexto(ArgumentMatchers.eq("bradesco"), ArgumentMatchers.any())).thenReturn("BBDC3 ou BBDC4?");
        var consultas = new ConsultasDiretas(ferramentas,
                Mockito.mock(AlertaUsuarioTools.class), cotacao);
        assertEquals("BBDC3 ou BBDC4?", consultas.executar(1L, "qual o valor de bradesco").orElseThrow());
        assertTrue(consultas.executar(1L, "Não compre ação de bradesco").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Reserva de emergência", "pode ser Reserva de emergência", "quero chamar de Reserva de emergência", "nome: Reserva de emergência", "o nome vai ser Reserva de emergência"})
    void nomeEmRespostaNaturalMantemGrafiaDoUsuario(String resposta) {
        Long dono = usuarios.obterOuCriar(951L, 951L).getIdUsuario();
        assertEquals("Qual nome você quer dar à carteira?", ferramentas.responderCriacao(dono, "quero montar uma carteira", false).orElseThrow());
        assertTrue(carteiras.listar(dono).isEmpty());
        assertTrue(ferramentas.responderCriacao(dono, resposta, true).orElseThrow().contains("criada"));
        assertEquals("Reserva de emergência", carteiras.listar(dono).getFirst().getNome());
    }

    @ParameterizedTest
    @ValueSource(strings = {"cancelar", "não", "desisti", "sim", "ok", "qual o preço?", "me diga o preço", "comprar ITUB4"})
    void respostaSemNomeNaoCriaCarteira(String resposta) {
        Long dono = usuarios.obterOuCriar(952L, 952L).getIdUsuario();
        ferramentas.responderCriacao(dono, resposta, true);
        assertTrue(carteiras.listar(dono).isEmpty());
    }

    @BeforeEach
    void criarCliente() {
        mvc = webAppContextSetup(context).build();
    }

    @Test
    void primeiraConversaCriaUsuarioEConsultaApenasSuaCarteira() {
        assertTrue(inicio.execute("", 50L, 51L).contains("investimentos"));
        Long primeiro = usuarios.buscarIdPorTelegram(50L);
        assertEquals(primeiro, usuarios.obterOuCriar(50L, 51L).getIdUsuario());
        Long segundo = usuarios.obterOuCriar(60L, 61L).getIdUsuario();
        assertNotEquals(primeiro, segundo);
        carteiras.criar(primeiro, "Minha carteira");
        carteiras.criar(segundo, "Outra carteira");
        when(ia.conversation(primeiro, 51L, "minhas carteiras"))
                .thenAnswer(invocation -> ferramentas.listar(new ToolContext(Map.of("usuarioId", primeiro))));
        String resposta = conversa.execute(50L, 51L, "minhas carteiras");
        assertTrue(resposta.contains("Minha carteira"));
        assertFalse(resposta.contains("Outra carteira"));
    }

    @Test
    void carteiraEPosicoesSaoAssociadasAoUsuario() throws Exception {
        Long dono = usuarios.obterOuCriar(50L, 51L).getIdUsuario();
        usuarios.obterOuCriar(60L, 61L);
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket("PETR4");
        ativo.setNome("Petrobras");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        var carteira = carteiras.criar(dono, "Principal");
        carteiras.registrarLancamento(dono, carteira.getId(), "PETR4", TipoOperacaoEnum.ENTRADA,
                10, new BigDecimal("30"), LocalDateTime.now());
        mvc.perform(get("/v1/minhas-carteiras/{id}", carteira.getId()).header("X-Telegram-User-Id", "50"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.posicoes[0].ticket").value("PETR4"))
                .andExpect(jsonPath("$.posicoes[0].lancamentos[0].quantidade").value(10));
        mvc.perform(get("/v1/minhas-carteiras/{id}", carteira.getId()).header("X-Telegram-User-Id", "60"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Carteira não encontrada"));
        mvc.perform(post("/v1/minhas-carteiras").header("X-Telegram-User-Id", "50")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Informe um nome de carteira válido"));
        mvc.perform(get("/v1/meu-usuario").header("X-Telegram-User-Id", "50"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.idTelegramUsuario").value(50));
        assertThrows(BadRequestException.class, () -> carteiras.registrarLancamento(dono, carteira.getId(),
                "PETR4", TipoOperacaoEnum.SAIDA, 11, BigDecimal.TEN, LocalDateTime.now()));
    }

    @Test
    void alertasEExcluirCarteiraPreservamDono() {
        Long dono = usuarios.obterOuCriar(70L, 71L).getIdUsuario();
        Long outro = usuarios.obterOuCriar(80L, 81L).getIdUsuario();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket("VALE3");
        ativo.setNome("Vale");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        var carteira = carteiras.criar(dono, "Principal");
        var alerta = alertas.criar(dono, "VALE3", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("60"));
        LocalDateTime instante = LocalDateTime.now();
        var cotacao = cotacoes.registrar("VALE3", new BigDecimal("50"), instante, "teste");
        assertEquals(cotacao.getId(), cotacoes.registrar("VALE3", new BigDecimal("50"), instante, "teste").getId());
        assertTrue(alertas.listar(outro).isEmpty());
        assertThrows(ResourceNotFoundException.class, () -> alertas.cancelar(outro, alerta.getId()));
        alertas.cancelar(dono, alerta.getId());
        assertEquals(StatusAlertaEnum.CANCELADO, alertas.listar(dono).getFirst().getStatus());
        assertThrows(ResourceNotFoundException.class, () -> carteiras.excluir(outro, carteira.getId()));
        carteiras.excluir(dono, carteira.getId());
        assertThrows(ResourceNotFoundException.class, () -> carteiras.buscar(dono, carteira.getId()));
    }

    @Test
    void contratosGeradosAceitamDatasEEnumsNasRotas() throws Exception {
        Long dono = usuarios.obterOuCriar(90L, 91L).getIdUsuario();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket("ITUB4");
        ativo.setNome("Itaú");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        var carteira = carteiras.criar(dono, "Principal");
        String data = LocalDateTime.now().minusMinutes(1).withNano(0).toString();

        mvc.perform(post("/v1/minhas-carteiras/{id}/lancamentos", carteira.getId())
                        .header("X-Telegram-User-Id", "90").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticket\":\"ITUB4\",\"tipo\":\"ENTRADA\",\"quantidade\":2,\"precoUnitario\":30,\"data\":\"" + data + "\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/v1/minhas-carteiras/{id}", carteira.getId()).header("X-Telegram-User-Id", "90"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.posicoes[0].lancamentos[0].tipo").value("ENTRADA"));
        mvc.perform(post("/v1/meus-alertas").header("X-Telegram-User-Id", "90")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticket\":\"ITUB4\",\"condicao\":\"MAIOR_IGUAL\",\"precoAlvo\":40}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.condicao").value("MAIOR_IGUAL"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
        mvc.perform(post("/v1/mercado/cotacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticket\":\"ITUB4\",\"preco\":30,\"fonte\":\"teste\",\"data\":\"" + data + "\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.ativo.ticket").value("ITUB4"));
        mvc.perform(post("/v1/mercado/cotacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticket\":\"ITUB4\",\"preco\":30,\"fonte\":\"teste\",\"data\":\"inválida\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/ping")).andExpect(status().isOk()).andExpect(content().string("ok"));
    }

    @Test
    void cadastroDeAtivoContinuaDisponivelPelaApi() throws Exception {
        mvc.perform(post("/v1/mercado/ativos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticket\":\"BOVA11\",\"nome\":\"ETF\",\"tipo\":\"ETF\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.ticket").value("BOVA11"));
    }

    @Test
    void historicoPaginadoRespeitaLimiteEPropriedade() throws Exception {
        Long dono = usuarios.obterOuCriar(771L, 771L).getIdUsuario();
        usuarios.obterOuCriar(772L, 772L);
        var ativo = new AtivoVariavelDomain();
        ativo.setTicket("PAGE4");
        ativo.setNome("Teste de paginação");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        Long id = carteiras.criar(dono, "Histórico").getId();
        carteiras.registrarLancamento(dono, id, "PAGE4", TipoOperacaoEnum.ENTRADA, 2, BigDecimal.TEN, LocalDateTime.now());
        mvc.perform(get("/v1/minhas-carteiras/{id}/historico", id).header("X-Telegram-User-Id", "771")
                        .param("ticket", "PAGE4").param("tamanho", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/v1/minhas-carteiras/{id}/historico", id).header("X-Telegram-User-Id", "772")
                        .param("ticket", "PAGE4"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/v1/minhas-carteiras/{id}/historico", id).header("X-Telegram-User-Id", "771")
                        .param("ticket", "PAGE4").param("tamanho", "101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void naoPermiteVendaAntesDaCompra() {
        Long dono = usuarios.obterOuCriar(110L, 111L).getIdUsuario();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket("PETR4");
        ativo.setNome("Petrobras");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        Long carteiraId = carteiras.criar(dono, "Principal").getId();
        LocalDateTime compra = LocalDateTime.of(2026, 1, 10, 12, 0);
        carteiras.registrarLancamento(dono, carteiraId, "PETR4", TipoOperacaoEnum.ENTRADA, 10, BigDecimal.TEN, compra);

        assertThrows(BadRequestException.class, () -> carteiras.registrarLancamento(dono, carteiraId,
                "PETR4", TipoOperacaoEnum.SAIDA, 10, BigDecimal.TEN, compra.minusDays(5)));
    }

    @Test
    void naoPermiteVendaRetroativaQueInvalidaVendaPosterior() {
        Long dono = usuarios.obterOuCriar(120L, 121L).getIdUsuario();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket("VALE3");
        ativo.setNome("Vale");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        Long carteiraId = carteiras.criar(dono, "Principal").getId();
        LocalDateTime compra = LocalDateTime.of(2026, 1, 1, 12, 0);
        carteiras.registrarLancamento(dono, carteiraId, "VALE3", TipoOperacaoEnum.ENTRADA, 10, BigDecimal.TEN, compra);
        carteiras.registrarLancamento(dono, carteiraId, "VALE3", TipoOperacaoEnum.SAIDA, 8, BigDecimal.TEN, compra.plusDays(9));

        assertThrows(BadRequestException.class, () -> carteiras.registrarLancamento(dono, carteiraId,
                "VALE3", TipoOperacaoEnum.SAIDA, 3, BigDecimal.TEN, compra.plusDays(4)));
    }

    @Test
    void aceitaVendaRetroativaQuandoTodoOHistoricoContinuaValido() {
        Long dono = usuarios.obterOuCriar(130L, 131L).getIdUsuario();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket("ITUB4");
        ativo.setNome("Itaú");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        Long carteiraId = carteiras.criar(dono, "Principal").getId();
        LocalDateTime compra = LocalDateTime.of(2026, 1, 1, 12, 0);
        carteiras.registrarLancamento(dono, carteiraId, "ITUB4", TipoOperacaoEnum.ENTRADA, 10, BigDecimal.TEN, compra);
        carteiras.registrarLancamento(dono, carteiraId, "ITUB4", TipoOperacaoEnum.SAIDA, 8, BigDecimal.TEN, compra.plusDays(9));
        // Para datas e horários iguais, a operação já registrada vem primeiro.
        carteiras.registrarLancamento(dono, carteiraId, "ITUB4", TipoOperacaoEnum.SAIDA, 2, BigDecimal.TEN, compra);

        assertEquals(3, carteiras.buscar(dono, carteiraId).getAtivoPosicaoVariavelList()
                .getFirst().getAtivoLancamentoList().size());
    }
}
