package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.CadastraAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.model.AlertaDomain;

public class CadastraAlertaUseCaseImpl implements CadastraAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public CadastraAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public void cadastraAlerta(AlertaDomain domain) {

    }
}
