package com.quantia;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

import com.quantia.application.port.input.ChatbotUseCase;
import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.application.usecase.usuario.UsuarioTelegramUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;
import com.quantia.entrypoint.telegram.handler.StartCommandHandler;

import jakarta.persistence.EntityManager;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:quantia;MODE=MySQL;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.datasource.driver-class-name=org.h2.Driver",
            "quantia.api.enabled=true",
            "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.jpa.show-sql=false",
            "spring.ai.ollama.chat.model=qwen3:1.7b",
            "telegram.enabled=false"
        })
@Transactional
class FluxoCarteiraIntegrationTest {
    @MockitoBean private AiConversationPort ia;

    @Autowired private AtivoMercadoUseCase ativos;

    @Autowired private CarteiraUsuarioUseCase carteiras;

    @Autowired private UsuarioTelegramUseCase usuarios;

    @Autowired private StartCommandHandler inicio;

    @Autowired private ChatbotUseCase conversa;

    @Autowired private CarteiraUsuarioTools ferramentas;

    @Autowired private AlertaUsuarioUseCase alertas;

    @Autowired private CotacaoMercadoUseCase cotacoes;

    @Autowired private WebApplicationContext context;

    @Autowired private EntityManager entityManager;

    private MockMvc mvc;

    @Test
    void consultaCompletaNaoFazUmaConsultaPorPosicao() {
        Long dono = usuarios.obterOuCriar(931L, 931L).getIdUsuario();
        var carteira = carteiras.criar(dono, "Multiplos ativos");
        assertNotNull(carteira.getDataCriacao());
        for (String ticket : List.of("AAA1", "BBB2", "CCC3")) {
            var ativo = new AtivoVariavelDomain();
            ativo.setTicket(ticket);
            ativo.setNome(ticket);
            ativo.setTipo(TipoVariavelEnum.ACAO);
            ativos.cadastrar(ativo);
            carteiras.registrarLancamento(
                    dono,
                    carteira.getId(),
                    ticket,
                    TipoOperacaoEnum.ENTRADA,
                    2,
                    BigDecimal.TEN,
                    LocalDateTime.now());
        }
        entityManager.flush();
        entityManager.clear();
        var estatisticas =
                entityManager
                        .getEntityManagerFactory()
                        .unwrap(SessionFactory.class)
                        .getStatistics();
        boolean anterior = estatisticas.isStatisticsEnabled();
        estatisticas.setStatisticsEnabled(true);
        estatisticas.clear();
        try {
            var resultado = carteiras.buscar(dono, carteira.getId());
            assertEquals(3, resultado.getAtivoPosicaoVariavelList().size());
            assertTrue(
                    resultado.getAtivoPosicaoVariavelList().stream()
                            .allMatch(p -> p.getAtivoLancamentoList().size() == 1));
            assertTrue(
                    estatisticas.getPrepareStatementCount() <= 3,
                    "Consultas SQL: " + estatisticas.getPrepareStatementCount());
        } finally {
            estatisticas.setStatisticsEnabled(anterior);
        }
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
                .thenAnswer(
                        invocation ->
                                ferramentas.listar(new ToolContext(Map.of("usuarioId", primeiro))));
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
        carteiras.registrarLancamento(
                dono,
                carteira.getId(),
                "PETR4",
                TipoOperacaoEnum.ENTRADA,
                10,
                new BigDecimal("30"),
                LocalDateTime.now());
        mvc.perform(
                        get("/v1/minhas-carteiras/{id}", carteira.getId())
                                .header("X-Telegram-User-Id", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posicoes[0].ticket").value("PETR4"))
                .andExpect(jsonPath("$.posicoes[0].lancamentos[0].quantidade").value(10));
        mvc.perform(
                        get("/v1/minhas-carteiras/{id}", carteira.getId())
                                .header("X-Telegram-User-Id", "60"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Carteira não encontrada"));
        mvc.perform(
                        post("/v1/minhas-carteiras")
                                .header("X-Telegram-User-Id", "50")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"nome\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Informe um nome de carteira válido"));
        mvc.perform(get("/v1/meu-usuario").header("X-Telegram-User-Id", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTelegramUsuario").value(50));
        assertThrows(
                BadRequestException.class,
                () ->
                        carteiras.registrarLancamento(
                                dono,
                                carteira.getId(),
                                "PETR4",
                                TipoOperacaoEnum.SAIDA,
                                11,
                                BigDecimal.TEN,
                                LocalDateTime.now()));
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
        var alerta =
                alertas.criar(
                        dono, "VALE3", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("60"));
        LocalDateTime instante = LocalDateTime.now();
        var cotacao = cotacoes.registrar("VALE3", new BigDecimal("50"), instante, "teste");
        assertEquals(
                cotacao.getId(),
                cotacoes.registrar("VALE3", new BigDecimal("50"), instante, "teste").getId());
        assertTrue(alertas.listar(outro).isEmpty());
        assertThrows(
                ResourceNotFoundException.class, () -> alertas.cancelar(outro, alerta.getId()));
        alertas.cancelar(dono, alerta.getId());
        assertEquals(StatusAlertaEnum.CANCELADO, alertas.listar(dono).getFirst().getStatus());
        assertThrows(
                ResourceNotFoundException.class, () -> carteiras.excluir(outro, carteira.getId()));
        carteiras.excluir(dono, carteira.getId());
        assertThrows(
                ResourceNotFoundException.class, () -> carteiras.buscar(dono, carteira.getId()));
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

        mvc.perform(
                        post("/v1/minhas-carteiras/{id}/lancamentos", carteira.getId())
                                .header("X-Telegram-User-Id", "90")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"ticket\":\"ITUB4\",\"tipo\":\"ENTRADA\",\"quantidade\":2,\"precoUnitario\":30,\"data\":\""
                                                + data
                                                + "\"}"))
                .andExpect(status().isCreated());
        mvc.perform(
                        get("/v1/minhas-carteiras/{id}", carteira.getId())
                                .header("X-Telegram-User-Id", "90"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posicoes[0].lancamentos[0].tipo").value("ENTRADA"));
        mvc.perform(
                        post("/v1/meus-alertas")
                                .header("X-Telegram-User-Id", "90")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"ticket\":\"ITUB4\",\"condicao\":\"MAIOR_IGUAL\",\"precoAlvo\":40}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.condicao").value("MAIOR_IGUAL"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
        mvc.perform(
                        post("/v1/mercado/cotacoes")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"ticket\":\"ITUB4\",\"preco\":30,\"fonte\":\"teste\",\"data\":\""
                                                + data
                                                + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ativo.ticket").value("ITUB4"));
        mvc.perform(
                        post("/v1/mercado/cotacoes")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"ticket\":\"ITUB4\",\"preco\":30,\"fonte\":\"teste\",\"data\":\"inválida\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/ping")).andExpect(status().isOk()).andExpect(content().string("ok"));
    }

    @Test
    void cadastroDeAtivoContinuaDisponivelPelaApi() throws Exception {
        mvc.perform(
                        post("/v1/mercado/ativos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"ticket\":\"BOVA11\",\"nome\":\"ETF\",\"tipo\":\"ETF\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticket").value("BOVA11"));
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
        carteiras.registrarLancamento(
                dono,
                id,
                "PAGE4",
                TipoOperacaoEnum.ENTRADA,
                2,
                BigDecimal.TEN,
                LocalDateTime.now());
        mvc.perform(
                        get("/v1/minhas-carteiras/{id}/historico", id)
                                .header("X-Telegram-User-Id", "771")
                                .param("ticket", "PAGE4")
                                .param("tamanho", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(
                        get("/v1/minhas-carteiras/{id}/historico", id)
                                .header("X-Telegram-User-Id", "772")
                                .param("ticket", "PAGE4"))
                .andExpect(status().isNotFound());
        mvc.perform(
                        get("/v1/minhas-carteiras/{id}/historico", id)
                                .header("X-Telegram-User-Id", "771")
                                .param("ticket", "PAGE4")
                                .param("tamanho", "101"))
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
        carteiras.registrarLancamento(
                dono, carteiraId, "PETR4", TipoOperacaoEnum.ENTRADA, 10, BigDecimal.TEN, compra);

        assertThrows(
                BadRequestException.class,
                () ->
                        carteiras.registrarLancamento(
                                dono,
                                carteiraId,
                                "PETR4",
                                TipoOperacaoEnum.SAIDA,
                                10,
                                BigDecimal.TEN,
                                compra.minusDays(5)));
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
        carteiras.registrarLancamento(
                dono, carteiraId, "VALE3", TipoOperacaoEnum.ENTRADA, 10, BigDecimal.TEN, compra);
        carteiras.registrarLancamento(
                dono,
                carteiraId,
                "VALE3",
                TipoOperacaoEnum.SAIDA,
                8,
                BigDecimal.TEN,
                compra.plusDays(9));

        assertThrows(
                BadRequestException.class,
                () ->
                        carteiras.registrarLancamento(
                                dono,
                                carteiraId,
                                "VALE3",
                                TipoOperacaoEnum.SAIDA,
                                3,
                                BigDecimal.TEN,
                                compra.plusDays(4)));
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
        carteiras.registrarLancamento(
                dono, carteiraId, "ITUB4", TipoOperacaoEnum.ENTRADA, 10, BigDecimal.TEN, compra);
        carteiras.registrarLancamento(
                dono,
                carteiraId,
                "ITUB4",
                TipoOperacaoEnum.SAIDA,
                8,
                BigDecimal.TEN,
                compra.plusDays(9));
        // Para datas e horários iguais, a operação já registrada vem primeiro.
        carteiras.registrarLancamento(
                dono, carteiraId, "ITUB4", TipoOperacaoEnum.SAIDA, 2, BigDecimal.TEN, compra);

        assertEquals(
                3,
                carteiras
                        .buscar(dono, carteiraId)
                        .getAtivoPosicaoVariavelList()
                        .getFirst()
                        .getAtivoLancamentoList()
                        .size());
    }
}
