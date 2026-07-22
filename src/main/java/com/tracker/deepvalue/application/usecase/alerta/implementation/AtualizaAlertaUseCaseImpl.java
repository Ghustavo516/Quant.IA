package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.AtualizaAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.exception.AlertaNotFoundException;
import com.tracker.deepvalue.domain.model.AlertaDomain;

public class AtualizaAlertaUseCaseImpl implements AtualizaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public AtualizaAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public void atualizaAlerta(Long idAlerta, StatusAlertaEnum statusAlertaEnum) {

        AlertaDomain domain = alertaDomainService.consultaPorId(idAlerta);
        if(domain == null) throw new AlertaNotFoundException();

        domain.setStatusAlertaEnum(statusAlertaEnum);
        alertaDomainService.cadastraOuAtualizaAlerta(domain);
    }
}
