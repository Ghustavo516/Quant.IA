package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.usecase.alerta.AtualizaAlertaUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

public class AtualizaAlertaUseCaseImpl implements AtualizaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public AtualizaAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public void atualizaAlerta(Long idAlerta, StatusAlertaEnum statusAlertaEnum) {
        AlertaDomain domain = alertaDomainService.consultaPorId(idAlerta);
        domain.setStatusAlertaEnum(statusAlertaEnum);
        alertaDomainService.cadastraOuAtualizaAlerta(domain);
    }
}
