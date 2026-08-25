package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.DeletaAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;

public class DeletaAlertaUseCaseImpl implements DeletaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public DeletaAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public void cancelaAlerta(Long id) {
        AlertaDomain domain = alertaDomainService.consultaPorId(id);
        domain.setStatusAlertaEnum(StatusAlertaEnum.CANCELADO);
        alertaDomainService.cadastraOuAtualizaAlerta(domain);
    }
}
