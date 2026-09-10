package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.usecase.alerta.DeletaAlertaUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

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
