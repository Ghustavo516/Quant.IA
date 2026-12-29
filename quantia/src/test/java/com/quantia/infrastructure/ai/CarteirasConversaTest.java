package com.quantia.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.model.EstadoConversa;
import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.domain.model.CarteiraPosicoesDomain;
import com.quantia.entrypoint.ai.tools.AtivoMercadoTools;
import com.quantia.entrypoint.ai.tools.CarteiraUsuarioTools;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.ai.chat.model.ToolContext;

import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

class CarteirasConversaTest {
    private final CarteiraUsuarioUseCase carteiras = mock(CarteiraUsuarioUseCase.class);
    private final AtivoMercadoUseCase ativos = mock(AtivoMercadoUseCase.class);
    private final OperacoesIdempotentesPort operacoes = mock(OperacoesIdempotentesPort.class);
    private final EstadoConversa estado = new EstadoConversa();
    private final CarteirasConversa router = new CarteirasConversa(new CarteiraUsuarioTools(carteiras, operacoes),
        new AtivoMercadoTools(ativos, operacoes), new ObjectMapper());

    @BeforeEach
    void operacoesReaisComBackendControlado() {
        when(operacoes.executar(anyString(), any())).thenAnswer(i -> {
            Supplier<String> acao = i.getArgument(1);
            return acao.get();
        });
    }

    @Test
    void criaCarteiraEmEtapasComNomeOriginal() {
        var carteira = carteira(9L, "Reserva de emergência");
        when(carteiras.criar(42L, "Reserva de emergência")).thenReturn(carteira);
        assertEquals("Qual nome você quer dar à carteira?", responder("quero criar uma carteira"));
        assertTrue(responder("Reserva de emergência").contains("criada com ID 9"));
        verify(carteiras).criar(42L, "Reserva de emergência");
    }

    @Test
    void criaRenomeiaEExcluiCarteiraComDadosLiterais() {
        when(carteiras.criar(42L, "Viagem")).thenReturn(carteira(9L, "Viagem"));
        when(carteiras.renomear(42L, 9L, "Aposentadoria")).thenReturn(carteira(9L, "Aposentadoria"));
        assertTrue(responder("Crie uma carteira chamada Viagem para mim.").contains("Viagem"));
        assertTrue(responder("Renomeie a carteira de ID 9 para Aposentadoria.").contains("Aposentadoria"));
        assertTrue(responder("Exclua minha carteira de ID 9.").contains("excluídos"));
        verify(carteiras).excluir(42L, 9L);
    }

    @Test
    void duasComprasDistintasNaoReutilizamTickerOuQuantidade() {
        responder("Registre uma compra de 3 CASA4 por R$ 25,50 cada na carteira de ID 9.");
        responder("Registre uma compra de 4 CASF11 por R$ 100,00 cada na carteira de ID 9.");
        verify(carteiras).registrarLancamento(eq(42L), eq(9L), eq("CASA4"), eq(TipoOperacaoEnum.ENTRADA),
            eq(3), argThat(preco -> preco.compareTo(new BigDecimal("25.50")) == 0), isNull());
        verify(carteiras).registrarLancamento(eq(42L), eq(9L), eq("CASF11"), eq(TipoOperacaoEnum.ENTRADA),
            eq(4), argThat(preco -> preco.compareTo(new BigDecimal("100.00")) == 0), isNull());
    }

    @Test
    void compraEmEtapasPreservaTickerEDataSemConfundirArtigoAComAcaoAmericana() {
        when(carteiras.listarResumo(42L)).thenReturn(List.of(carteira(9L, "Natural")));
        responder("Comprei TEST8. Quero registrar essa compra na minha carteira.");
        String resposta = responder("Foram 10 unidades a 35,50 cada, na carteira Natural. A compra foi ontem.");
        assertTrue(resposta.contains("registrado"), resposta);
        verify(carteiras).registrarLancamento(eq(42L), eq(9L), eq("TEST8"), eq(TipoOperacaoEnum.ENTRADA),
            eq(10), argThat(preco -> preco.compareTo(new BigDecimal("35.50")) == 0),
            eq(LocalDate.now().minusDays(1).atStartOfDay()));
    }

    @Test
    void cadastraSomenteDadosExplicitamenteInformados() {
        when(ativos.cadastrar(any())).thenAnswer(i -> i.getArgument(0));
        assertTrue(responder("Cadastre o ativo TEST6 com nome Ativo Teste e tipo ACAO.").contains("TEST6"));
        verify(ativos).cadastrar(argThat(a -> a.getTicket().equals("TEST6") && a.getNome().equals("Ativo Teste")));
    }

    @Test
    void cadastroDoReadmePreservaNomeEntreVirgulas() {
        when(ativos.cadastrar(any())).thenAnswer(i -> i.getArgument(0));
        assertTrue(responder("Cadastre PETR4, Petrobras, como ação.").contains("PETR4"));
        verify(ativos).cadastrar(argThat(a -> a.getTicket().equals("PETR4") && a.getNome().equals("Petrobras")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"999999999999999999999999999999999", "-9", "0", "9.5"})
    void idExplicitoInvalidoNuncaUsaCarteiraSelecionada(String id) {
        estado.carteira(9L, "Principal");
        String resposta = responder("Exclua a carteira de ID " + id + ".");
        assertTrue(resposta.contains("inválido"), resposta);
        verifyNoInteractions(carteiras);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-01-09T13:30:00Z", "2026-01-09T10:30:00-03:00",
        "2026-01-09T10:30:00.123456-03:00"})
    void dataIsoMantemOffsetEFracaoSemTruncarInstante(String data) {
        assertTrue(responder("Registre uma compra de 3 PETR4 por R$ 35,50 na carteira de ID 9 em "
            + data + ".").contains("registrado"));
        verify(carteiras).registrarLancamento(eq(42L), eq(9L), eq("PETR4"), eq(TipoOperacaoEnum.ENTRADA),
            eq(3), argThat(preco -> preco.compareTo(new BigDecimal("35.50")) == 0),
            eq(OffsetDateTime.parse(data).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()));
    }

    @Test
    void consultaCarteirasEPosicoesComIdentidadeDoContexto() {
        when(carteiras.listarResumo(42L)).thenReturn(List.of(carteira(9L, "Principal")));
        when(carteiras.consultarPosicoes(42L, 9L)).thenReturn(new CarteiraPosicoesDomain(9L, "Principal", List.of()));
        assertTrue(responder("Quais são as minhas carteiras?").contains("Principal"));
        assertTrue(responder("Qual a posição da carteira de ID 9?").contains("Principal"));
        verify(carteiras).consultarPosicoes(42L, 9L);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Como eu crio uma carteira? Explique sem criar nada.", "Não crie uma carteira Principal.",
        "Vale a pena comprar PETR4?", "me fale sobre o Google", "Olá, tudo bem?", "Crie uma carteira e registre uma compra"})
    void mensagensForaDoFluxoReconhecidoNaoInvocamFerramentas(String mensagem) {
        assertTrue(router.responder(mensagem, estado, contexto(mensagem)).isEmpty());
        verifyNoInteractions(carteiras, ativos);
    }

    private String responder(String mensagem) {
        return router.responder(mensagem, estado, contexto(mensagem)).orElseThrow();
    }

    private ToolContext contexto(String mensagem) {
        return new ToolContext(Map.of("usuarioId", 42L, "estadoConversa", estado, "mensagemOriginal", mensagem,
            "registroFerramentas", new RegistroFerramentas()));
    }

    private CarteiraDomain carteira(Long id, String nome) {
        var carteira = new CarteiraDomain();
        carteira.setId(id);
        carteira.setNome(nome);
        return carteira;
    }
}
