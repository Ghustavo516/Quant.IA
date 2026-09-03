package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.usecase.alerta.ConsultaAllAlertaUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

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
        carteiraDomainService.getId(idCarteira);
        return alertaDomainService.consultaAllAlertas(idCarteira, statusAlertaEnum);
    }
}
