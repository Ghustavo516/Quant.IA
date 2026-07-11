package com.tracker.deepvalue.application.usecase.alerta;

import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.Optional;

public interface ConsultaAlertaUseCase {

    Optional<AlertaDomain> consultaAlertaPorId(Long id);
}
