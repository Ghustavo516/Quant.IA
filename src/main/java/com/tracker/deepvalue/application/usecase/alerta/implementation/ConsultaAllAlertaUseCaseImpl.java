package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.ConsultaAllAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.List;

public class ConsultaAllAlertaUseCaseImpl implements ConsultaAllAlertaUseCase {

    private final AlertaDomainService alertaDomainService;
    private final CarteiraDomainService carteiraDomainService;

    public ConsultaAllAlertaUseCaseImpl(AlertaDomainService alertaDomainService,
                                        CarteiraDomainService carteiraDomainService) {
        this.alertaDomainService = alertaDomainService;
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum) {
        carteiraDomainService.consultaPorId(idCarteira);
        return alertaDomainService.consultaAllAlertas(idCarteira, statusAlertaEnum);
    }
}
