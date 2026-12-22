package com.quantia.application.usecase.usuario;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.quantia.application.gateway.UsuarioGateway;
import com.quantia.application.usecase.usuario.implementation.UsuarioTelegramUseCaseImpl;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.UsuarioDomain;

import org.junit.jupiter.api.Test;

import java.util.Optional;

class UsuarioTelegramUseCaseTest {
    private final UsuarioGateway gateway = mock(UsuarioGateway.class);

    private final UsuarioTelegramUseCaseImpl useCase = new UsuarioTelegramUseCaseImpl(gateway);

    @Test
    void criaUsuarioNaPrimeiraMensagem() {
        when(gateway.salvar(any()))
                .thenAnswer(
                        invocation -> {
                            UsuarioDomain usuario = invocation.getArgument(0);
                            usuario.setIdUsuario(7L);
                            return usuario;
                        });
        var usuario = useCase.obterOuCriar(55L, 56L);
        assertEquals(7L, usuario.getIdUsuario());
        assertEquals(55L, usuario.getIdTelegramUsuario());
        assertEquals(56L, usuario.getIdConversaTelegram());
        verify(gateway).salvar(usuario);
    }

    @Test
    void reutilizaUsuarioExistenteEAtualizaConversaQuandoNecessario() {
        UsuarioDomain existente = new UsuarioDomain();
        existente.setIdUsuario(7L);
        existente.setIdTelegramUsuario(55L);
        existente.setIdConversaTelegram(56L);
        when(gateway.buscarPorTelegram(55L)).thenReturn(Optional.of(existente));
        assertSame(existente, useCase.obterOuCriar(55L, 56L));
        verify(gateway, never()).salvar(any());
        when(gateway.salvar(existente)).thenReturn(existente);
        assertEquals(57L, useCase.obterOuCriar(55L, 57L).getIdConversaTelegram());
        verify(gateway).salvar(existente);
    }

    @Test
    void rejeitaIdentificadoresInvalidos() {
        assertThrows(BadRequestException.class, () -> useCase.obterOuCriar(null, 1L));
        assertThrows(BadRequestException.class, () -> useCase.obterOuCriar(1L, 0L));
        verifyNoInteractions(gateway);
    }
}
