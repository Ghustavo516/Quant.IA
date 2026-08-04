package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HistoricoPrecoGateway {

    Optional<HistoricoPrecoDomain> findById(Long id);

    List<HistoricoPrecoDomain> findByTicketId(Long idTicket, LocalDateTime dataInicio, LocalDateTime dataFim);

    HistoricoPrecoDomain save(HistoricoPrecoDomain domain);

    void delete(HistoricoPrecoDomain domain);
}
