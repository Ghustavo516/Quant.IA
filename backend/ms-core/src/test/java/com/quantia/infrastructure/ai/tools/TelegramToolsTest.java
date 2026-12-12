package com.quantia.infrastructure.ai.tools;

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
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TelegramToolsTest {

    @Test
    void nomeExplicitoDaCarteiraPrevaleceSobreIdSugeridoPeloModelo() {
        var useCase = mock(CarteiraUsuarioUseCase.class);
        var tools = new CarteiraUsuarioTools(useCase);
        var carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Natural");
        when(useCase.listarResumo(42L)).thenReturn(List.of(carteira));
        var contexto = new ToolContext(Map.of("usuarioId", 42L,
                "mensagemUsuario", "Foram 10 unidades a 35,50 cada, na carteira Natural. A compra foi ontem."));

        tools.registrar(999L, null, "TEST8", TipoOperacaoEnum.ENTRADA, 10,
                new BigDecimal("35.50"), "ontem", contexto);

        verify(useCase).registrarLancamento(eq(42L), eq(9L), eq("TEST8"),
                eq(TipoOperacaoEnum.ENTRADA), eq(10), eq(new BigDecimal("35.50")), any());
    }

    @Test
    void saldoAcumuladoNaoTransbordaLimiteDeInteiro() {
        var useCase = mock(CarteiraUsuarioUseCase.class);
        var tools = new CarteiraUsuarioTools(useCase);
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
        when(useCase.consultarPosicoes(42L, 9L)).thenReturn(new CarteiraPosicoesDomain(9L,
                "Principal", List.of(new PosicaoSaldoDomain("PETR4", "Petrobras",
                TipoVariavelEnum.ACAO, new BigDecimal("4294967293")))));

        assertTrue(tools.consultar(9L, new ToolContext(Map.of("usuarioId", 42L)))
                .contains("PETR4: 4294967293 unidade(s)"));
    }

    @Test
    void carteiraUsaUsuarioDoContextoParaCriarAlterarEExcluir() {
        CarteiraUsuarioUseCase useCase = mock(CarteiraUsuarioUseCase.class);
        CarteiraUsuarioTools tools = new CarteiraUsuarioTools(useCase);
        ToolContext contexto = new ToolContext(Map.of("usuarioId", 42L, "mensagemUsuario", "Crie uma carteira chamada Principal."));
        CarteiraDomain carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Principal");
        when(useCase.criar(42L, "Principal")).thenReturn(carteira);
        when(useCase.renomear(42L, 9L, "Principal")).thenReturn(carteira);
        when(useCase.criar(42L, "Inválida")).thenThrow(new BadRequestException("Nome inválido"));
        assertEquals("Nome inválido", tools.criar("Inválida", new ToolContext(Map.of("usuarioId", 42L, "mensagemUsuario", "Crie uma carteira chamada Inválida."))));

        assertTrue(tools.criar("Principal", contexto).contains("9"));
        assertTrue(tools.renomear(9L, "Principal", contexto).contains("Principal"));
        tools.registrar(9L, "PETR4", TipoOperacaoEnum.ENTRADA, 10, new BigDecimal("35.00"), contexto);
        tools.excluir(9L, contexto);

        verify(useCase).criar(42L, "Principal");
        verify(useCase).renomear(42L, 9L, "Principal");
        verify(useCase).registrarLancamento(42L, 9L, "PETR4", TipoOperacaoEnum.ENTRADA,
                10, new BigDecimal("35.00"), null);
        verify(useCase).excluir(42L, 9L);
        assertThrows(IllegalStateException.class, () -> tools.excluir(9L, new ToolContext(Map.of())));
    }

    @Test
    void naoCriaCarteiraComNomeInventadoPeloModelo() {
        var useCase = mock(CarteiraUsuarioUseCase.class);
        var tools = new CarteiraUsuarioTools(useCase);
        var contexto = new ToolContext(Map.of("usuarioId", 42L, "mensagemUsuario", "quero criar uma carteira"));
        assertEquals(CarteiraUsuarioTools.PEDIR_NOME, tools.criar("Minha Primeira Carteira", contexto));
        assertEquals(CarteiraUsuarioTools.PEDIR_NOME, tools.criar("uma carteira", contexto));
        assertEquals(CarteiraUsuarioTools.PEDIR_NOME, tools.criar("Principal", new ToolContext(Map.of("usuarioId", 42L))));
        assertEquals(CarteiraUsuarioTools.PEDIR_NOME, tools.criar("Sim", new ToolContext(Map.of("usuarioId", 42L, "mensagemUsuario", "sim", "aguardandoNomeCarteira", true))));
        verifyNoInteractions(useCase);
    }

    @Test
    void nomeDeOutraMensagemNaoAutorizaCadastro() {
        var useCase = mock(CarteiraUsuarioUseCase.class);
        var tools = new CarteiraUsuarioTools(useCase);
        for (String mensagem : List.of("Não crie uma carteira chamada Principal.", "Como criar uma carteira chamada Principal?", "Crie uma carteira chamada Reserva.")) {
            assertEquals(CarteiraUsuarioTools.PEDIR_NOME, tools.criar("Principal", new ToolContext(Map.of("usuarioId", 42L, "mensagemUsuario", mensagem))));
        }
        verifyNoInteractions(useCase);
    }

    @Test
    void alertaUsaUsuarioDoContextoERejeitaContextoAusente() {
        AlertaUsuarioUseCase useCase = mock(AlertaUsuarioUseCase.class);
        AlertaUsuarioTools tools = new AlertaUsuarioTools(useCase);
        ToolContext contexto = new ToolContext(Map.of("usuarioId", 42L));
        AlertaDomain alertaDomain = new AlertaDomain();
        alertaDomain.setId(8L);
        when(useCase.criar(42L, "PETR4", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("40")))
                .thenReturn(alertaDomain);

        assertTrue(tools.criar("PETR4", TipoCondicaoAlertaEnum.MAIOR_IGUAL,
                new BigDecimal("40"), contexto).contains("8"));
        tools.cancelar(8L, contexto);
        verify(useCase).cancelar(42L, 8L);
        assertThrows(IllegalStateException.class, () -> tools.cancelar(8L, new ToolContext(Map.of())));
    }
}
