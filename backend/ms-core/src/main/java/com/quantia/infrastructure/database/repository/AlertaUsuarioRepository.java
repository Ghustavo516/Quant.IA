package com.quantia.infrastructure.database.repository;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AlertaUsuarioRepository extends JpaRepository<AlertaUsuarioEntity, Long> {

    List<AlertaUsuarioEntity> findByIdUsuario(Long idUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AlertaUsuarioEntity> findByIdAndIdUsuario(Long id, Long idUsuario);

    @Query("select a.id from AlertaUsuarioEntity a where a.status = :status")
    List<Long> buscarIdsPorStatus(@Param("status") StatusAlertaEnum status);

    @Query("select a.id, a.ativo.codigo from AlertaUsuarioEntity a where a.status = :status")
    List<Object[]> buscarIdsETicketsPorStatus(@Param("status") StatusAlertaEnum status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AlertaUsuarioEntity a where a.id = :id")
    Optional<AlertaUsuarioEntity> buscarParaAlteracao(@Param("id") Long id);
}
