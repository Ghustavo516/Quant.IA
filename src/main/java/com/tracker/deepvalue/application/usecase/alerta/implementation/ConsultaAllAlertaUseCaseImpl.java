package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.ConsultaAllAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.List;

public class ConsultaAllAlertaUseCaseImpl implements ConsultaAllAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public ConsultaAllAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum) {
        return alertaDomainService.consultaAllAlertas(idCarteira, statusAlertaEnum);
    }
}
