package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.AtualizaAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;

public class AtualizaAlertaUseCaseImpl implements AtualizaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public AtualizaAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public void atualizaAlerta(Long idCarteira, Long idAlerta) {

    }
}
