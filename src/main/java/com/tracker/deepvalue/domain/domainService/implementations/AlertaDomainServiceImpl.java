package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.AlertaGateway;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.model.AlertaDomain;

public class AlertaDomainServiceImpl implements AlertaDomainService {

    private final AlertaGateway alertaGateway;

    public AlertaDomainServiceImpl(AlertaGateway alertaGateway) {
        this.alertaGateway = alertaGateway;
    }

    @Override
    public AlertaDomain consultaPorId(Long idAlerta) {
        return null;
    }

    @Override
    public AlertaDomain cadastraOuAtualizaAlerta(AlertaDomain domain) {
        return null;
    }

    @Override
    public void deletaAlerta(Long idAlerta) {

    }
}
