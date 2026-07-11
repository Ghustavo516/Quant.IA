package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.ConsultaAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.Optional;

public class ConsultaAlertaUseCaseImpl implements ConsultaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public ConsultaAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public Optional<AlertaDomain> consultaAlertaPorId(Long id) {
        return Optional.ofNullable(null);
    }
}
