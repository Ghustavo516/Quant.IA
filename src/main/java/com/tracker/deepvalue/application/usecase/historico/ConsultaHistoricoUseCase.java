package com.tracker.deepvalue.application.usecase.historico;

import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

import java.time.LocalDateTime;
import java.util.List;

public interface ConsultaHistoricoUseCase {

    HistoricoPrecoDomain consultaPorId(Long id);

    List<HistoricoPrecoDomain> consultaPorTicket(Long idTicket, LocalDateTime dataInicio, LocalDateTime dataFim);
}
