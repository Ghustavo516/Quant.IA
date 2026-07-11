package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.gateway.AlertaGateway;
import com.tracker.deepvalue.application.usecase.alerta.DeletaAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;

public class DeletaAlertaUseCaseImpĺ implements DeletaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public DeletaAlertaUseCaseImpĺ(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public void cancelaAlerta(Long id) {

    }
}
