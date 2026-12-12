package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.NotificacaoAlertaEntity;
import com.quantia.infrastructure.database.enums.StatusNotificacaoEnum;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NotificacaoAlertaRepository extends JpaRepository<NotificacaoAlertaEntity, Long> {
    @Query("""
            select n.id from NotificacaoAlertaEntity n
            where n.status in :status
               and n.disponivelEm <= :agora order by n.id
            """)
    List<Long> buscarDisponiveis(@Param("agora") LocalDateTime agora,
                                 @Param("status") Collection<StatusNotificacaoEnum> status, Pageable pagina);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from NotificacaoAlertaEntity n where n.id = :id")
    Optional<NotificacaoAlertaEntity> bloquear(@Param("id") Long id);
}
