package com.quantia;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.application.usecase.usuario.TelegramVinculoUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavel;
import com.quantia.infrastructure.config.security.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:quantia;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "jwt.secret=a-test-secret-with-at-least-32-bytes",
        "telegram.enabled=false", "springdoc.api-docs.enabled=false", "springdoc.swagger-ui.enabled=false"
})
@Transactional
class FluxoCarteiraIntegrationTest {

    @Autowired private AtivoMercadoUseCase ativos;
    @Autowired private CarteiraUsuarioUseCase carteiras;
    @Autowired private TelegramVinculoUseCase vinculo;
    @Autowired private AlertaUsuarioUseCase alertas;
    @Autowired private CotacaoMercadoUseCase cotacoes;
    @Autowired private JwtUtil jwt;
    @Autowired private WebApplicationContext context;
    private MockMvc mvc;

    @BeforeEach
    void criarCliente() {
        mvc = webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void carteiraEPosicoesSaoAcessiveisSomentePeloDono() throws Exception {
        AtivoVariavel ativo = new AtivoVariavel();
        ativo.setTicket("PETR4");
        ativo.setNome("Petrobras");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        var carteira = carteiras.criar(10L, "Principal");
        carteiras.registrarLancamento(10L, carteira.getId(), "PETR4", TipoOperacaoEnum.ENTRADA,
                10, new BigDecimal("30"), LocalDateTime.now());
        assertEquals(10, carteiras.buscar(10L, carteira.getId()).getAtivoPosicaoVariavelList()
                .getFirst().getAtivoLancamentoList().getFirst().getQuantidade());
        assertThrows(ResourceNotFoundException.class, () -> carteiras.buscar(11L, carteira.getId()));
        assertThrows(BadRequestException.class, () -> carteiras.registrarLancamento(10L, carteira.getId(),
                "PETR4", TipoOperacaoEnum.SAIDA, 11, BigDecimal.TEN, LocalDateTime.now()));

        String dono = "Bearer " + jwt.generateToken("dono", "10");
        String outro = "Bearer " + jwt.generateToken("outro", "11");
        mvc.perform(get("/ping")).andExpect(status().isOk());
        mvc.perform(get("/v1/minhas-carteiras/{id}", carteira.getId())).andExpect(status().isUnauthorized());
        mvc.perform(get("/v1/minhas-carteiras/{id}", carteira.getId()).header("Authorization", dono))
                .andExpect(status().isOk());
        mvc.perform(get("/v1/minhas-carteiras/{id}", carteira.getId()).header("Authorization", outro))
                .andExpect(status().isNotFound());
        mvc.perform(get("/v1/meu-usuario").header("Authorization", dono)).andExpect(status().isOk());
        mvc.perform(post("/v1/mercado/ativos").header("Authorization", dono)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticket\":\"ITUB4\",\"nome\":\"Itaú\",\"tipo\":\"ACAO\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void codigoDeTelegramESomenteDeUmUso() {
        String codigo = vinculo.gerarCodigo(20L);
        vinculo.vincular(codigo, 30L, 30L);
        assertEquals(20L, vinculo.buscarUsuario(30L).orElseThrow());
        assertThrows(BadRequestException.class, () -> vinculo.vincular(codigo, 30L, 30L));
    }

    @Test
    void alertasPertencemAoUsuarioECotacoesSaoCompartilhadas() {
        AtivoVariavel ativo = new AtivoVariavel();
        ativo.setTicket("VALE3");
        ativo.setNome("Vale");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        LocalDateTime instante = LocalDateTime.now();
        var cotacao = cotacoes.registrar("VALE3", new BigDecimal("50.00"), instante, "teste");
        assertEquals(cotacao.getId(), cotacoes.registrar("VALE3", new BigDecimal("50.00"), instante, "teste").getId());
        assertThrows(BadRequestException.class,
                () -> cotacoes.registrar("VALE3", new BigDecimal("0.00001"), instante, "teste"));
        var alerta = alertas.criar(10L, "VALE3", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("60"));
        assertEquals(0, cotacoes.consultarUltima("VALE3").getPreco().compareTo(new BigDecimal("50")));
        assertEquals(1, alertas.listar(10L).size());
        assertTrue(alertas.listar(11L).isEmpty());
        assertThrows(ResourceNotFoundException.class, () -> alertas.cancelar(11L, alerta.getId()));
        alertas.cancelar(10L, alerta.getId());
        assertEquals(StatusAlertaEnum.CANCELADO, alertas.listar(10L).getFirst().getStatus());
    }

    @Test
    void excluirCarteiraRemovePosicoesEApenasODonoPodeExcluir() {
        AtivoVariavel ativo = new AtivoVariavel();
        ativo.setTicket("ITUB4");
        ativo.setNome("Itaú");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
        var carteira = carteiras.criar(10L, "Para excluir");
        carteiras.registrarLancamento(10L, carteira.getId(), "ITUB4", TipoOperacaoEnum.ENTRADA,
                5, BigDecimal.TEN, LocalDateTime.now());
        assertThrows(ResourceNotFoundException.class, () -> carteiras.excluir(11L, carteira.getId()));
        carteiras.excluir(10L, carteira.getId());
        assertThrows(ResourceNotFoundException.class, () -> carteiras.buscar(10L, carteira.getId()));
    }

    @Test
    void somenteAdministradorPodeCadastrarAtivoCompartilhado() throws Exception {
        String token = Jwts.builder().setSubject("admin").claim("token_type", "access")
                .claim("userId", "1").claim("role", "ADMIN")
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor("a-test-secret-with-at-least-32-bytes".getBytes(StandardCharsets.UTF_8)),
                        SignatureAlgorithm.HS256).compact();
        mvc.perform(post("/v1/mercado/ativos").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticket\":\"BOVA11\",\"nome\":\"ETF\",\"tipo\":\"ETF\"}"))
                .andExpect(status().isCreated());
        assertEquals("BOVA11", ativos.buscar("BOVA11").getTicket());
    }
}
