package com.quantia.entrypoint.ai.tools;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.model.EstadoConversa;
import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.domain.model.AtivoLancamentoVariavelDomain;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Date;

class CarteiraConversaSeguraTest {

    private final CarteiraUsuarioUseCase useCase = mock(CarteiraUsuarioUseCase.class);
    private final CarteiraUsuarioTools tools = new CarteiraUsuarioTools(useCase, mock(OperacoesIdempotentesPort.class));
    private final EstadoConversa estado = new EstadoConversa();
    private final ToolContext contexto = new ToolContext(Map.of("usuarioId", 42L, "estadoConversa", estado));

    @Test
    void trocaDeAtivoNaoReaproveitaPrecoQuantidadeOuDataDoPedidoAnterior() {
        tools.registrar(null, null, "PETR4", TipoOperacaoEnum.ENTRADA, 10, BigDecimal.TEN, "ontem", contexto);

        String resposta = tools.registrar(9L, null, "VALE3", TipoOperacaoEnum.ENTRADA, null, null, null, contexto);

        assertTrue(resposta.contains("quantidade"), resposta);
        assertTrue(resposta.contains("preço por unidade"), resposta);
        assertEquals("VALE3", estado.ticket());
        assertNull(estado.quantidade());
        assertNull(estado.preco());
        assertNull(estado.data());
        verifyNoInteractions(useCase);
    }

    @Test
    void trocaDeCompraParaVendaNaoReaproveitaDadosDeCompraPendente() {
        tools.registrar(null, null, "PETR4", TipoOperacaoEnum.ENTRADA, 10, BigDecimal.TEN, null, contexto);
        String resposta = tools.registrar(9L, null, "PETR4", TipoOperacaoEnum.SAIDA, null, null, null, contexto);
        assertTrue(resposta.contains("quantidade"), resposta);
        assertTrue(resposta.contains("preço por unidade"), resposta);
        assertEquals(TipoOperacaoEnum.SAIDA, estado.tipo());
        verifyNoInteractions(useCase);
    }

    @Test
    void trocaDeCarteiraNaoReaproveitaPrecoEDataDePedidoParcial() {
        tools.registrar(9L, null, "PETR4", TipoOperacaoEnum.ENTRADA, null, BigDecimal.TEN, "ontem", contexto);
        String resposta = tools.registrar(10L, null, "PETR4", TipoOperacaoEnum.ENTRADA, 5, null, null, contexto);
        assertTrue(resposta.contains("preço por unidade"), resposta);
        assertNull(estado.preco());
        assertNull(estado.data());
        verifyNoInteractions(useCase);
    }

    @Test
    void consultaPorNomeAmbiguoPedeIdSemAfirmarQueCarteiraNaoExiste() {
        var primeira = carteira(1L);
        var segunda = carteira(2L);
        when(useCase.listarResumo(42L)).thenReturn(List.of(primeira, segunda));
        String resposta = tools.consultar(null, "Principal", contexto);
        assertTrue(resposta.contains("mais de uma"), resposta);
        assertTrue(resposta.contains("ID"), resposta);
        verify(useCase, never()).consultarPosicoes(any(), any());
    }

    @Test
    void precoEmDolaresNaoEhRegistradoComoReais() {
        var contextoDolar = new ToolContext(Map.of("usuarioId", 42L, "estadoConversa", estado,
            "mensagemOriginal", "Comprei 2 GOOGL por US$ 290 cada na carteira 9"));
        String resposta = tools.registrar(9L, null, "GOOGL", TipoOperacaoEnum.ENTRADA, 2,
            new BigDecimal("290"), null, contextoDolar);
        assertTrue(resposta.contains("BRL"), resposta);
        assertTrue(resposta.contains("não faço conversão"), resposta);
        verifyNoInteractions(useCase);
        assertNull(estado.ticket());
    }

    @Test
    void historicoMantemUsuarioPaginaEValoresRegistrados() {
        var lancamento = new AtivoLancamentoVariavelDomain();
        lancamento.setTipoOperacao(TipoOperacaoEnum.ENTRADA);
        lancamento.setQuantidade(3);
        lancamento.setPrecoUnitario(new BigDecimal("31.41"));
        lancamento.setData(new Date());
        when(useCase.listarLancamentos(42L, 9L, "TOTS3", 0, 20)).thenReturn(List.of(lancamento));

        String resposta = tools.historico(9L, null, "TOTS3", null, null, contexto);
        assertTrue(resposta.contains("Compra: 3 unidade(s) a R$ 31,41"), resposta);
        verify(useCase).listarLancamentos(42L, 9L, "TOTS3", 0, 20);
    }

    private CarteiraDomain carteira(Long id) {
        var carteira = new CarteiraDomain();
        carteira.setId(id);
        carteira.setNome("Principal");
        return carteira;
    }
}
