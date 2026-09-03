package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.usecase.alerta.ConsultaAlertaUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.model.AlertaDomain;

import java.util.Optional;

public class ConsultaAlertaUseCaseImpl implements ConsultaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public ConsultaAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public AlertaDomain consultaAlertaPorId(Long id) {
        return alertaDomainService.consultaPorId(id);
    }
}
