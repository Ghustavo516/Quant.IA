package com.quantia.application.usecase.usuario;

import com.quantia.domain.exception.BadRequestException;
import com.quantia.infrastructure.database.entities.UsuarioTelegramEntity;
import com.quantia.infrastructure.database.repository.UsuarioTelegramRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class TelegramVinculoUseCaseTest {

    private final UsuarioTelegramRepository repository = mock(UsuarioTelegramRepository.class);
    private final TelegramVinculoUseCase useCase = new TelegramVinculoUseCase(repository);

    @Test
    void vinculaContaComCodigoTemporarioEApagaOCodigo() {
        UsuarioTelegramEntity usuario = new UsuarioTelegramEntity();
        usuario.setIdUsuario(3L);
        when(repository.buscarParaAlteracao(3L)).thenReturn(Optional.of(usuario));
        String codigo = useCase.gerarCodigo(3L);
        assertNotEquals(codigo, usuario.getCodigoHash());
        when(repository.buscarPorCodigoParaAlteracao(usuario.getCodigoHash())).thenReturn(Optional.of(usuario));

        useCase.vincular(codigo, 55L, 55L);

        assertEquals(55L, usuario.getIdTelegramUsuario());
        assertNull(usuario.getCodigoHash());
        assertNull(usuario.getCodigoExpiraEm());
    }

    @Test
    void rejeitaCodigoExpiradoETelegramVinculadoAOOutroUsuario() {
        UsuarioTelegramEntity usuario = new UsuarioTelegramEntity();
        usuario.setIdUsuario(3L);
        usuario.setCodigoExpiraEm(Instant.now().minusSeconds(1));
        when(repository.buscarPorCodigoParaAlteracao(anyString())).thenReturn(Optional.of(usuario));
        assertThrows(BadRequestException.class, () -> useCase.vincular("codigo", 55L, 55L));

        usuario.setCodigoExpiraEm(Instant.now().plusSeconds(60));
        UsuarioTelegramEntity outro = new UsuarioTelegramEntity();
        outro.setIdUsuario(4L);
        when(repository.findByIdTelegramUsuario(55L)).thenReturn(Optional.of(outro));
        assertThrows(BadRequestException.class, () -> useCase.vincular("codigo", 55L, 55L));
        assertNull(usuario.getIdTelegramUsuario());
    }
}
