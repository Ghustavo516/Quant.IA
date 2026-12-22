package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface AlertaUsuarioRepository
        extends JpaRepository<AlertaUsuarioEntity, Long>, AlertaUsuarioRepositoryCustom {

    List<AlertaUsuarioEntity> findByIdUsuario(Long idUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AlertaUsuarioEntity> findByIdAndIdUsuario(Long id, Long idUsuario);
}
