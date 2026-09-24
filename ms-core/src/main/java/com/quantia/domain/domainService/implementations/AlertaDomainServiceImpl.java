package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.AlertaGateway;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AlertaDomain;

import java.util.List;

public class AlertaDomainServiceImpl implements AlertaDomainService {

    private final AlertaGateway alertaGateway;

    public AlertaDomainServiceImpl(AlertaGateway alertaGateway) {
        this.alertaGateway = alertaGateway;
    }

    @Override
    public AlertaDomain consultaPorId(Long idAlerta) {
        return alertaGateway.getAlertaById(idAlerta)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta não encontrado"));
    }

    @Override
    public List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum) {
        return alertaGateway.getAllAlertas(idCarteira, statusAlertaEnum);
    }

    @Override
    public AlertaDomain cadastraOuAtualizaAlerta(AlertaDomain domain) {
        return alertaGateway.saveOrUpdateAlerta(domain);
    }

    @Override
    public void deletaAlerta(AlertaDomain alertaDomain) {
        alertaGateway.deleteAlerta(alertaDomain);
    }
}
