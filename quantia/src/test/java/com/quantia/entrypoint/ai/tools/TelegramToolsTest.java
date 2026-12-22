package com.quantia.entrypoint.ai.tools;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.AtivoLancamentoVariavelDomain;
import com.quantia.domain.model.AtivoPosicaoVariavelDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.domain.model.CarteiraPosicoesDomain;
import com.quantia.domain.model.PosicaoSaldoDomain;
import com.quantia.infrastructure.database.repository.OperacaoExecutadaRepository;
import com.quantia.infrastructure.idempotency.OperacoesIdempotentes;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

class TelegramToolsTest {

    private final OperacoesIdempotentes operacoes =
            new OperacoesIdempotentes(
                    mock(OperacaoExecutadaRepository.class),
                    mock(PlatformTransactionManager.class));

    @Test
    void saldoAcumuladoNaoTransbordaLimiteDeInteiro() {
        var useCase = mock(CarteiraUsuarioUseCase.class);
        var tools = new CarteiraUsuarioTools(useCase, operacoes);
        var ativo = new AtivoVariavelDomain();
        ativo.setTicket("PETR4");
        var compra = new AtivoLancamentoVariavelDomain();
        compra.setTipoOperacao(TipoOperacaoEnum.ENTRADA);
        compra.setQuantidade(Integer.MAX_VALUE);
        var venda = new AtivoLancamentoVariavelDomain();
        venda.setTipoOperacao(TipoOperacaoEnum.SAIDA);
        venda.setQuantidade(1);
        var posicao = new AtivoPosicaoVariavelDomain();
        posicao.setAtivoVariavel(ativo);
        posicao.setAtivoLancamentoList(List.of(compra, compra, venda));
        var carteira = new CarteiraDomain();
        carteira.setNome("Principal");
        carteira.setAtivoPosicaoVariavelList(List.of(posicao));
        when(useCase.consultarPosicoes(42L, 9L))
                .thenReturn(
                        new CarteiraPosicoesDomain(
                                9L,
                                "Principal",
                                List.of(
                                        new PosicaoSaldoDomain(
                                                "PETR4",
                                                "Petrobras",
                                                TipoVariavelEnum.ACAO,
                                                new BigDecimal("4294967293")))));

        assertTrue(
                tools.consultar(9L, null, new ToolContext(Map.of("usuarioId", 42L)))
                        .contains("PETR4: 4294967293 unidade(s)"));
    }

    @Test
    void carteiraUsaUsuarioDoContextoParaCriarAlterarEExcluir() {
        CarteiraUsuarioUseCase useCase = mock(CarteiraUsuarioUseCase.class);
        CarteiraUsuarioTools tools = new CarteiraUsuarioTools(useCase, operacoes);
        ToolContext contexto = new ToolContext(Map.of("usuarioId", 42L));
        CarteiraDomain carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Principal");
        when(useCase.criar(42L, "Principal")).thenReturn(carteira);
        when(useCase.renomear(42L, 9L, "Principal")).thenReturn(carteira);
        when(useCase.criar(42L, "Inválida")).thenThrow(new BadRequestException("Nome inválido"));
        assertEquals(
                "Nome inválido",
                tools.criar("Inválida", new ToolContext(Map.of("usuarioId", 42L))));

        assertTrue(tools.criar("Principal", contexto).contains("9"));
        assertTrue(tools.renomear(9L, "Principal", contexto).contains("Principal"));
        tools.registrar(
                9L,
                null,
                "PETR4",
                TipoOperacaoEnum.ENTRADA,
                10,
                new BigDecimal("35.00"),
                null,
                contexto);
        tools.excluir(9L, contexto);

        verify(useCase).criar(42L, "Principal");
        verify(useCase).renomear(42L, 9L, "Principal");
        verify(useCase)
                .registrarLancamento(
                        42L,
                        9L,
                        "PETR4",
                        TipoOperacaoEnum.ENTRADA,
                        10,
                        new BigDecimal("35.00"),
                        null);
        verify(useCase).excluir(42L, 9L);
        assertThrows(
                IllegalStateException.class, () -> tools.excluir(9L, new ToolContext(Map.of())));
    }

    @Test
    void alertaUsaUsuarioDoContextoERejeitaContextoAusente() {
        AlertaUsuarioUseCase useCase = mock(AlertaUsuarioUseCase.class);
        AlertaUsuarioTools tools = new AlertaUsuarioTools(useCase, operacoes);
        ToolContext contexto = new ToolContext(Map.of("usuarioId", 42L));
        AlertaDomain alertaDomain = new AlertaDomain();
        alertaDomain.setId(8L);
        when(useCase.criar(42L, "PETR4", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("40")))
                .thenReturn(alertaDomain);

        assertTrue(
                tools.criar(
                                "PETR4",
                                TipoCondicaoAlertaEnum.MAIOR_IGUAL,
                                new BigDecimal("40"),
                                contexto)
                        .contains("8"));
        tools.cancelar(8L, contexto);
        verify(useCase).cancelar(42L, 8L);
        assertThrows(
                IllegalStateException.class, () -> tools.cancelar(8L, new ToolContext(Map.of())));
    }
}
