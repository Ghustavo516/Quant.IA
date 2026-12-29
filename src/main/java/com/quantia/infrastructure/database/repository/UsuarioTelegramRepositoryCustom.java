package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.UsuarioEntity;

import java.util.Optional;

public interface UsuarioTelegramRepositoryCustom {

    Optional<UsuarioEntity> buscarParaAlteracao(Long id);
}
