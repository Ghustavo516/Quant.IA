package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.UsuarioEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioTelegramRepository
        extends JpaRepository<UsuarioEntity, Long>, UsuarioTelegramRepositoryCustom {

    Optional<UsuarioEntity> findByIdTelegramUsuario(Long idTelegramUsuario);
}
