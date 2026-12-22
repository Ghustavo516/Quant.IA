package com.quantia.application.usecase.carteira;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.gateway.CarteiraUsuarioGateway;
import com.quantia.application.usecase.carteira.implementation.CarteiraUsuarioUseCaseImpl;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CarteiraDomain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

class CarteiraUsuarioUseCaseTest {

    private final CarteiraUsuarioGateway gateway = mock(CarteiraUsuarioGateway.class);
    private final CarteiraUsuarioUseCaseImpl useCase = new CarteiraUsuarioUseCaseImpl(gateway);

    @Test
    void consultaSempreUsaIdentidadeDoUsuario() {
        CarteiraDomain carteira = new CarteiraDomain();
        carteira.setId(9L);
        when(gateway.buscar(1L, 9L)).thenReturn(Optional.of(carteira));
        when(gateway.buscar(2L, 9L)).thenReturn(Optional.empty());
        when(gateway.listar(1L)).thenReturn(List.of(carteira));

        assertEquals(9L, useCase.buscar(1L, 9L).getId());
        assertThrows(ResourceNotFoundException.class, () -> useCase.buscar(2L, 9L));
        assertEquals(1, useCase.listar(1L).size());
        verify(gateway).buscar(1L, 9L);
        verify(gateway).buscar(2L, 9L);
        verify(gateway).listar(1L);
    }

    @Test
    void criaCarteiraSomenteParaUsuarioInformadoEValido() {
        CarteiraDomain carteira = new CarteiraDomain();
        when(gateway.criar(1L, "Principal")).thenReturn(carteira);

        assertSame(carteira, useCase.criar(1L, " Principal "));
        assertThrows(BadRequestException.class, () -> useCase.criar(null, "Principal"));
        assertThrows(BadRequestException.class, () -> useCase.criar(1L, "  "));
        verify(gateway).criar(1L, "Principal");
        verifyNoMoreInteractions(gateway);
    }

    @Test
    void registraLancamentoComUsuarioETicketNormalizado() {
        LocalDateTime data = LocalDateTime.of(2026, 1, 5, 10, 0);
        useCase.registrarLancamento(
                1L, 9L, " petr4 ", TipoOperacaoEnum.ENTRADA, 10, new BigDecimal("35.00"), data);
        verify(gateway)
                .registrarLancamento(
                        1L,
                        9L,
                        "PETR4",
                        TipoOperacaoEnum.ENTRADA,
                        10,
                        new BigDecimal("35.00"),
                        data);
        assertThrows(
                BadRequestException.class,
                () ->
                        useCase.registrarLancamento(
                                1L,
                                9L,
                                "PETR4",
                                TipoOperacaoEnum.ENTRADA,
                                0,
                                BigDecimal.ONE,
                                data));
        assertThrows(
                BadRequestException.class,
                () ->
                        useCase.registrarLancamento(
                                1L,
                                9L,
                                "PETR4",
                                TipoOperacaoEnum.ENTRADA,
                                1,
                                new BigDecimal("1.001"),
                                data));
    }
}
