package com.tracker.deepvalue.application.usecase.historico;

import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

import java.util.Optional;

public interface ConsultaHistoricoUseCase {

    Optional<HistoricoPrecoDomain> consultaPorId(Long id);
}
