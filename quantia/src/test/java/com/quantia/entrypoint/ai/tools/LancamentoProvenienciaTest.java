package com.quantia.entrypoint.ai.tools;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.model.EstadoConversa;
import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.CarteiraDomain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.chat.model.ToolContext;

import java.math.BigDecimal;
import java.util.Map;
import java.util.function.Supplier;

class LancamentoProvenienciaTest {
    private final CarteiraUsuarioUseCase useCase = mock(CarteiraUsuarioUseCase.class);
    private final OperacoesIdempotentesPort operacoes = mock(OperacoesIdempotentesPort.class);
    private final CarteiraUsuarioTools tools = new CarteiraUsuarioTools(useCase, operacoes);
    private final EstadoConversa estado = new EstadoConversa();

    @Test
    void precoInventadoIgualAQuantidadeNaoEhAceito() {
        String resposta = tools.registrar(9L, null, "PETR4", TipoOperacaoEnum.ENTRADA, 10,
            BigDecimal.TEN, null, contexto("Registre uma compra de 10 PETR4 na carteira de ID 9"));
        assertTrue(resposta.contains("preço por unidade"), resposta);
        assertNull(estado.preco());
        assertEquals(10, estado.quantidade());
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void quantidadeInventadaIgualAPrecoNaoEhAceita() {
        String resposta = tools.registrar(9L, null, "PETR4", TipoOperacaoEnum.ENTRADA, 35,
            new BigDecimal("35"), null, contexto("Registre uma compra de PETR4 por R$ 35 na carteira de ID 9"));
        assertTrue(resposta.contains("quantidade"), resposta);
        assertNull(estado.quantidade());
        assertEquals(new BigDecimal("35"), estado.preco());
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void numeroDaCarteiraNaoComprovaQuantidadeNemPreco() {
        String resposta = tools.registrar(9L, null, "PETR4", TipoOperacaoEnum.ENTRADA, 9,
            new BigDecimal("9"), null, contexto("Registre uma compra de PETR4 na carteira de ID 9"));
        assertTrue(resposta.contains("quantidade"), resposta);
        assertTrue(resposta.contains("preço por unidade"), resposta);
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void tickerTipoEIdInventadosNaoSaoGravados() {
        String resposta = tools.registrar(9L, null, "ITAU4", TipoOperacaoEnum.ENTRADA, 10,
            new BigDecimal("35"), null, contexto("Registre 10 unidades a R$ 35"));
        assertTrue(resposta.contains("ticker"), resposta);
        assertTrue(resposta.contains("carteira"), resposta);
        assertTrue(resposta.contains("compra ou venda"), resposta);
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void continuacaoPreservaSomenteCamposConfirmadosAnteriormente() {
        prepararExecucao();
        tools.registrar(9L, null, "PETR4", TipoOperacaoEnum.ENTRADA, 10, null, null,
            contexto("Registre uma compra de 10 PETR4 na carteira de ID 9"));
        String resposta = tools.registrar(9L, null, "PETR4", TipoOperacaoEnum.ENTRADA, 10,
            new BigDecimal("35.50"), null, contexto("35,50"));
        assertTrue(resposta.contains("registrado"), resposta);
        verify(useCase).registrarLancamento(42L, 9L, "PETR4", TipoOperacaoEnum.ENTRADA,
            10, new BigDecimal("35.50"), null);
    }

    @Test
    void mudancaDeTickerNaoAceitaNumerosAntigosRepetidosPeloModelo() {
        tools.registrar(null, null, "PETR4", TipoOperacaoEnum.ENTRADA, 10, new BigDecimal("35"), "ontem",
            contexto("Registre uma compra de 10 PETR4 por 35 reais ontem"));
        String resposta = tools.registrar(9L, null, "VALE3", TipoOperacaoEnum.ENTRADA, 10,
            new BigDecimal("35"), "ontem", contexto("Agora registre uma compra de VALE3 na carteira ID 9"));
        assertTrue(resposta.contains("quantidade"), resposta);
        assertTrue(resposta.contains("preço por unidade"), resposta);
        assertNull(estado.data());
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void nomeInventadoNaoCriaCarteira() {
        String resposta = tools.criar("Principal", contexto("Quero criar uma carteira"));
        assertEquals("Qual nome você quer dar à carteira?", resposta);
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void idInventadoNaoRenomeiaNemExcluiCarteira() {
        String resposta = tools.renomear(9L, "Reserva", contexto("Renomeie a carteira para Reserva"));
        assertTrue(resposta.contains("ID"), resposta);
        assertTrue(tools.excluir(9L, contexto("Exclua uma carteira")).contains("ID"));
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void idSelecionadoPermiteRenomearSomenteComNomeExplicitamenteInformado() {
        prepararExecucao();
        estado.carteira(9L, "Principal");
        var carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Reserva");
        when(useCase.renomear(42L, 9L, "Reserva")).thenReturn(carteira);
        assertTrue(tools.renomear(9L, "Reserva", contexto("Renomeie a carteira para Reserva")).contains("Reserva"));
        verify(useCase).renomear(42L, 9L, "Reserva");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"1.234,56|1234.56", "35.50|35.50", "1.000|1000", "35,50|35.50"})
    void valoresConferidosAceitamSeparadoresSemLerParteDoNumero(String texto, String esperado) {
        var conferencia = new ConferenciaDadosConversa("preço: R$ " + texto);
        assertTrue(conferencia.numero(new BigDecimal(esperado)));
        assertTrue(conferencia.preco(new BigDecimal(esperado)));
        assertFalse(conferencia.numero(new BigDecimal("234")));
    }

    @Test
    void numeroPorExtensoOuTickerSemLimiteDePalavraNaoComprovamValores() {
        var conferencia = new ConferenciaDadosConversa("Dez unidades de PETR4F por trinta e cinco reais");
        assertFalse(conferencia.quantidade(10, "PETR4"));
        assertFalse(conferencia.preco(new BigDecimal("35")));
        assertFalse(conferencia.literal("PETR4"));
    }

    private ToolContext contexto(String mensagem) {
        return new ToolContext(Map.of("usuarioId", 42L, "estadoConversa", estado, "mensagemOriginal", mensagem));
    }

    private void prepararExecucao() {
        when(operacoes.executar(anyString(), any())).thenAnswer(i -> {
            Supplier<String> operacao = i.getArgument(1);
            return operacao.get();
        });
    }
}
