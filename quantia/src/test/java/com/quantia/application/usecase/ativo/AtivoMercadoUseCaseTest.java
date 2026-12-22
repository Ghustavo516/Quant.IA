package com.quantia.application.usecase.ativo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

import com.quantia.application.gateway.AtivoMercadoGateway;
import com.quantia.application.usecase.ativo.implementation.AtivoMercadoUseCaseImpl;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;

import org.junit.jupiter.api.Test;

import java.util.Optional;

class AtivoMercadoUseCaseTest {

    private final AtivoMercadoGateway gateway = mock(AtivoMercadoGateway.class);
    private final AtivoMercadoUseCaseImpl useCase = new AtivoMercadoUseCaseImpl(gateway);

    @Test
    void cadastraAtivoComTicketNormalizadoSemAceitarIdDoCliente() {
        AtivoVariavelDomain ativo = ativo(" petr4 ");
        ativo.setId(99L);
        when(gateway.salvar(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AtivoVariavelDomain resultado = useCase.cadastrar(ativo);

        assertNull(resultado.getId());
        assertEquals("PETR4", resultado.getTicket());
        verify(gateway)
                .salvar(
                        argThat(
                                salvo ->
                                        salvo.getId() == null
                                                && salvo.getTicket().equals("PETR4")));
    }

    @Test
    void naoCadastraTicketDuplicadoOuAtivoInvalido() {
        when(gateway.buscarPorTicket("PETR4")).thenReturn(Optional.of(ativo("PETR4")));
        assertThrows(BadRequestException.class, () -> useCase.cadastrar(ativo(" petr4 ")));
        assertThrows(BadRequestException.class, () -> useCase.cadastrar(ativo("  ")));
        verify(gateway, never()).salvar(any());
    }

    @Test
    void procuraTicketNormalizado() {
        when(gateway.buscarPorTicket("PETR4")).thenReturn(Optional.of(ativo("PETR4")));
        assertEquals("PETR4", useCase.buscar(" petr4 ").getTicket());
        assertThrows(ResourceNotFoundException.class, () -> useCase.buscar("VALE3"));
    }

    private AtivoVariavelDomain ativo(String ticket) {
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setTicket(ticket);
        ativo.setNome("Petrobras");
        ativo.setTipo(TipoVariavelEnum.ACAO);
        return ativo;
    }
}
