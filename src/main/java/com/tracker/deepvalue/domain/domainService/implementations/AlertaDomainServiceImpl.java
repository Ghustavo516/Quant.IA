package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.AlertaGateway;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.exception.ResourceNotFoundException;
import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.List;

public class AlertaDomainServiceImpl implements AlertaDomainService {

    private final AlertaGateway alertaGateway;

    public AlertaDomainServiceImpl(AlertaGateway alertaGateway) {
        this.alertaGateway = alertaGateway;
    }

    @Override
    public AlertaDomain consultaPorId(Long idAlerta) {
        return alertaGateway.getId(idAlerta)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta não encontrado"));
    }

    @Override
    public List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum) {
        return alertaGateway.getAll(idCarteira, statusAlertaEnum);
    }

    @Override
    public AlertaDomain cadastraOuAtualizaAlerta(AlertaDomain domain) {
        return alertaGateway.saveOrUpdate(domain);
    }

    @Override
    public void deletaAlerta(AlertaDomain alertaDomain) {
        alertaGateway.delete(alertaDomain);
    }
}
