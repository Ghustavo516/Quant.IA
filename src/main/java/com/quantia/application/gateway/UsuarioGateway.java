package com.quantia.application.gateway;

import com.quantia.domain.model.UsuarioDomain;

import java.util.Optional;

public interface UsuarioGateway {

    Optional<UsuarioDomain> buscarPorTelegram(Long idTelegramUsuario);

    Optional<UsuarioDomain> buscarPorId(Long id);

    UsuarioDomain salvar(UsuarioDomain usuario);
}
