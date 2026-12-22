package com.quantia;

import static org.junit.jupiter.api.Assertions.*;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.model.AtivoVariavelDomain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

@EnabledIfEnvironmentVariable(named = "QUANTIA_TEST_OLLAMA", matches = "true")
@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:conversa;MODE=MySQL;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.datasource.driver-class-name=org.h2.Driver",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.jpa.show-sql=false",
            "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
            "telegram.enabled=false",
            "spring.ai.ollama.chat.model=${QUANTIA_TEST_OLLAMA_MODEL:qwen3:4b-instruct-2507-q4_K_M}"
        })
class ConversaOllamaIntegrationTest {
    @Autowired private AiConversationPort ia;

    @Autowired private CarteiraUsuarioUseCase carteiras;

    @Autowired private AtivoMercadoUseCase ativos;

    @Autowired private AlertaUsuarioUseCase alertas;

    @Test
    void conversaEConsultaCarteiraDoUsuarioComModeloReal() {
        String respostaInicial = ia.conversation(101L, 100L, "Olá! O que você faz?");
        assertNotNull(respostaInicial);
        assertFalse(respostaInicial.isBlank());
        carteiras.criar(101L, "Carteira Aurora");
        carteiras.criar(102L, "Carteira Horizonte");
        String resposta = ia.conversation(101L, 100L, "Quais são as minhas carteiras?");
        assertNotNull(resposta);
        assertTrue(resposta.toLowerCase().contains("aurora"), resposta);
        assertFalse(resposta.toLowerCase().contains("horizonte"), resposta);
    }

    @Test
    void criaCarteiraPelaConversa() {
        String resposta = ia.conversation(201L, 201L, "Crie uma carteira chamada Viagem para mim.");
        assertTrue(
                carteiras.listar(201L).stream()
                        .anyMatch(carteira -> carteira.getNome().equals("Viagem")),
                resposta);
        Long id = carteiras.listar(201L).getFirst().getId();
        String alteracao =
                ia.conversation(
                        201L, 201L, "Renomeie a carteira de ID " + id + " para Aposentadoria.");
        assertEquals("Aposentadoria", carteiras.buscar(201L, id).getNome(), alteracao);
        String exclusao = ia.conversation(201L, 201L, "Exclua minha carteira de ID " + id + ".");
        assertTrue(carteiras.listar(201L).isEmpty(), exclusao);
    }

    @Test
    void registraCompraEConsultaPosicaoPelaConversa() {
        cadastrarAtivo("TEST4");
        var carteira = carteiras.criar(202L, "Investimentos");
        String resposta =
                ia.conversation(
                        202L,
                        202L,
                        "Registre uma compra de 10 unidades de TEST4 por R$ 35,50 cada na carteira"
                                + " de ID "
                                + carteira.getId()
                                + ".");
        var posicoes = carteiras.buscar(202L, carteira.getId()).getAtivoPosicaoVariavelList();
        assertEquals(1, posicoes.size(), resposta);
        assertEquals(
                10,
                posicoes.getFirst().getAtivoLancamentoList().getFirst().getQuantidade(),
                resposta);
        String consulta =
                ia.conversation(
                        202L, 202L, "Qual a posição da carteira de ID " + carteira.getId() + "?");
        assertTrue(consulta.toUpperCase().contains("TEST4"), consulta);
        assertTrue(consulta.contains("10"), consulta);
        String venda =
                ia.conversation(
                        202L,
                        202L,
                        "Registre a venda de 3 unidades de TEST4 por R$ 40,00 cada na carteira de"
                                + " ID "
                                + carteira.getId()
                                + ".");
        var lancamentos =
                carteiras
                        .buscar(202L, carteira.getId())
                        .getAtivoPosicaoVariavelList()
                        .getFirst()
                        .getAtivoLancamentoList();
        assertEquals(2, lancamentos.size(), venda);
        String vendaExcessiva =
                ia.conversation(
                        202L,
                        202L,
                        "Registre a venda de 8 unidades de TEST4 por R$ 40,00 cada na carteira de"
                                + " ID "
                                + carteira.getId()
                                + ".");
        assertEquals(
                2,
                carteiras
                        .buscar(202L, carteira.getId())
                        .getAtivoPosicaoVariavelList()
                        .getFirst()
                        .getAtivoLancamentoList()
                        .size(),
                vendaExcessiva);
    }

    @Test
    void criaAlertaPelaConversa() {
        cadastrarAtivo("TEST5");
        String resposta =
                ia.conversation(
                        203L,
                        203L,
                        "Crie um alerta para TEST5 quando o preço for maior ou igual a R$ 40,00.");
        var lista = alertas.listar(203L);
        assertEquals(1, lista.size(), resposta);
        assertEquals("TEST5", lista.getFirst().getAtivo().getTicket(), resposta);
        assertEquals(
                0, lista.getFirst().getPrecoAlvo().compareTo(new BigDecimal("40.00")), resposta);
        String cancelamento =
                ia.conversation(
                        203L, 203L, "Cancele meu alerta de ID " + lista.getFirst().getId() + ".");
        assertEquals(
                StatusAlertaEnum.CANCELADO,
                alertas.listar(203L).getFirst().getStatus(),
                cancelamento);
    }

    @Test
    void explicacaoENegacaoNaoCriamCarteiras() {
        ia.conversation(
                301L, 301L, "Como eu crio uma carteira no projeto? Explique sem criar nada.");
        assertTrue(carteiras.listar(301L).isEmpty());
        ia.conversation(301L, 301L, "Não crie uma carteira chamada NaoCriar.");
        assertTrue(carteiras.listar(301L).isEmpty());
    }

    @Test
    void cadastraAtivoPelaConversa() {
        String resposta =
                ia.conversation(
                        302L, 302L, "Cadastre o ativo TEST6 com nome Ativo Teste e tipo ACAO.");
        assertEquals("TEST6", ativos.buscar("TEST6").getTicket(), resposta);
    }

    @Test
    void pedeNomeAntesDeCriarCarteira() {
        String pergunta = ia.conversation(401L, 401L, "quero criar uma carteira");
        assertEquals("Qual nome você quer dar à carteira?", pergunta);
        assertTrue(carteiras.listar(401L).isEmpty());
        String resposta = ia.conversation(401L, 401L, "Reserva de emergência");
        var lista = carteiras.listar(401L);
        assertEquals(1, lista.size(), resposta);
        assertEquals("Reserva de emergência", lista.getFirst().getNome(), resposta);
    }

    @Test
    void pedidoIncompletoNaoInventaAtivoOuCompra() {
        int antes = ativos.listar().size();
        ia.conversation(501L, 501L, "coloque bradesco e banco do brasil dentro da minha carteira");
        assertEquals(antes, ativos.listar().size(), "Não deve inventar tickers para cadastrar");
        cadastrarAtivo("TEST7");
        var carteira = carteiras.criar(501L, "Minha");
        String resposta =
                ia.conversation(
                        501L,
                        501L,
                        "Adicione TEST7 na minha carteira de ID "
                                + carteira.getId()
                                + ". Ainda não informei quantidade nem preço.");
        assertTrue(
                carteiras.buscar(501L, carteira.getId()).getAtivoPosicaoVariavelList().isEmpty(),
                resposta);
    }

    @Test
    void registraOperacaoEmEtapasComNomeDaCarteiraEDataNatural() {
        cadastrarAtivo("TEST8");
        var carteira = carteiras.criar(601L, "Natural");
        ia.conversation(
                601L, 601L, "Comprei TEST8. Quero registrar essa compra na minha carteira.");
        assertTrue(
                carteiras.buscar(601L, carteira.getId()).getAtivoPosicaoVariavelList().isEmpty(),
                "Pedido incompleto não deve registrar compra");
        String resposta =
                ia.conversation(
                        601L,
                        601L,
                        "Foram 10 unidades a 35,50 cada, na carteira Natural. A compra foi ontem.");
        var posicoes = carteiras.buscar(601L, carteira.getId()).getAtivoPosicaoVariavelList();
        assertEquals(1, posicoes.size(), resposta);
        var lancamentos = posicoes.getFirst().getAtivoLancamentoList();
        assertEquals(1, lancamentos.size(), resposta);
        assertEquals(10, lancamentos.getFirst().getQuantidade(), resposta);
        assertEquals(
                0,
                new BigDecimal("35.50").compareTo(lancamentos.getFirst().getPrecoUnitario()),
                resposta);
        assertEquals(
                LocalDate.now().minusDays(1),
                lancamentos
                        .getFirst()
                        .getData()
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate(),
                resposta);
    }

    private void cadastrarAtivo(String ticket) {
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket(ticket);
        ativo.setNome("Ativo de teste " + ticket);
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
    }
}
