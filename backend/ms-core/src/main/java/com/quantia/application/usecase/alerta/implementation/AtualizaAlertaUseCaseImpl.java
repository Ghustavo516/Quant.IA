package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.usecase.alerta.AtualizaAlertaUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AlertaDomain;

public class AtualizaAlertaUseCaseImpl implements AtualizaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public AtualizaAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public AlertaDomain atualizaAlerta(Long idAlerta, StatusAlertaEnum statusAlertaEnum) {

        if (idAlerta == null) {
            throw new BadRequestException("Informe um alerta para prosseguir com a alteração");
        }

        if (statusAlertaEnum == null) {
            throw new BadRequestException("Informe o novo status do alerta");
        }

        AlertaDomain domain = alertaDomainService.consultaPorId(idAlerta);
        domain.setStatusAlertaEnum(statusAlertaEnum);
        return alertaDomainService.cadastraOuAtualizaAlerta(domain);
    }
}
