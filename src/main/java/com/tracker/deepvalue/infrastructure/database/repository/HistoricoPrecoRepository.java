package com.tracker.deepvalue.infrastructure.database.repository;

import com.tracker.deepvalue.infrastructure.database.entities.HistoricoPrecoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface HistoricoPrecoRepository extends JpaRepository<HistoricoPrecoEntity, Long> {

    List<HistoricoPrecoEntity> findByTicketId(Long ticketId);

    List<HistoricoPrecoEntity> findByTicketIdAndDatahoraBetween(Long ticketId, LocalDateTime inicio, LocalDateTime fim);

    List<HistoricoPrecoEntity> findByTicketIdAndDatahoraGreaterThanEqual(Long ticketId, LocalDateTime inicio);

    List<HistoricoPrecoEntity> findByTicketIdAndDatahoraLessThanEqual(Long ticketId, LocalDateTime fim);
}
