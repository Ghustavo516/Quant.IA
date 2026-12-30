package com.quantia.infrastructure.database.repository;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AlertaUsuarioRepository extends JpaRepository<AlertaUsuarioEntity, Long> {

    List<AlertaUsuarioEntity> findByIdUsuario(Long idUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AlertaUsuarioEntity> findByIdAndIdUsuario(Long id, Long idUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AlertaUsuarioEntity a where a.id = :id")
    Optional<AlertaUsuarioEntity> buscarParaAlteracao(Long id);

    @Query("select a.id from AlertaUsuarioEntity a where a.status = :status")
    List<Long> buscarIdsPorStatus(StatusAlertaEnum status);

    @Query("select a.id as id, a.ativo.codigo as ticket from AlertaUsuarioEntity a where a.status = :status")
    List<AlertaPendente> buscarIdsETicketsPorStatus(StatusAlertaEnum status);

    interface AlertaPendente {
        Long getId();

        String getTicket();
    }
}
