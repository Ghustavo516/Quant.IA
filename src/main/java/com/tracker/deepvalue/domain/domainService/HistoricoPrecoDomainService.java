package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

import java.time.LocalDateTime;
import java.util.List;

public interface HistoricoPrecoDomainService {

    HistoricoPrecoDomain consultaPorId(Long idHistorico);

    List<HistoricoPrecoDomain> consultaPorTicket(Long idTicket, LocalDateTime dataInicio, LocalDateTime dataFim);

    HistoricoPrecoDomain cadastraHistorico(HistoricoPrecoDomain domain);

    void deletaHistorico(Long idHistorico);
}
