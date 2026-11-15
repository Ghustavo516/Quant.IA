package com.quantia.infrastructure.ai.tools;

import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.CarteiraDomain;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TelegramToolsTest {

    @Test
    void carteiraUsaUsuarioDoContextoParaCriarAlterarEExcluir() {
        CarteiraUsuarioUseCase useCase = mock(CarteiraUsuarioUseCase.class);
        CarteiraUsuarioTools tools = new CarteiraUsuarioTools(useCase);
        ToolContext contexto = new ToolContext(Map.of("usuarioId", 42L));
        CarteiraDomain carteira = new CarteiraDomain();
        carteira.setId(9L);
        carteira.setNome("Principal");
        when(useCase.criar(42L, "Principal")).thenReturn(carteira);
        when(useCase.renomear(42L, 9L, "Principal")).thenReturn(carteira);
        when(useCase.criar(42L, "Inválida")).thenThrow(new BadRequestException("Nome inválido"));
        assertEquals("Nome inválido", tools.criar("Inválida", contexto));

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
