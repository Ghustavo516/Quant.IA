package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.UsuarioEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioTelegramRepository extends JpaRepository<UsuarioEntity, Long> {

    Optional<UsuarioEntity> findByIdTelegramUsuario(Long idTelegramUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UsuarioEntity u where u.idUsuario = :id")
    Optional<UsuarioEntity> buscarParaAlteracao(@Param("id") Long id);

}
