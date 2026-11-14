package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.UsuarioTelegramEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioTelegramRepository extends JpaRepository<UsuarioTelegramEntity, Long> {

    Optional<UsuarioTelegramEntity> findByIdTelegramUsuario(Long idTelegramUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UsuarioTelegramEntity u where u.idUsuario = :id")
    Optional<UsuarioTelegramEntity> buscarParaAlteracao(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UsuarioTelegramEntity u where u.codigoHash = :codigoHash")
    Optional<UsuarioTelegramEntity> buscarPorCodigoParaAlteracao(@Param("codigoHash") String codigoHash);
}
