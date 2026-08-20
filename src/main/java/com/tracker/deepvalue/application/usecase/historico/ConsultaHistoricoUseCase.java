package com.tracker.deepvalue.application.usecase.historico;

import java.time.LocalDateTime;
import java.util.List;

public interface ConsultaHistoricoUseCase {

    HistoricoPrecoDomain consultaPorId(Long id);

    List<HistoricoPrecoDomain> consultaPorTicket(Long idTicket, LocalDateTime dataInicio, LocalDateTime dataFim);
}
