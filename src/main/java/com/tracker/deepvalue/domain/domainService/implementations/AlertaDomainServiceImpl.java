package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.AlertaGateway;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.exception.AlertaNotFoundException;
import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.List;

public class AlertaDomainServiceImpl implements AlertaDomainService {

    private final AlertaGateway alertaGateway;

    public AlertaDomainServiceImpl(AlertaGateway alertaGateway) {
        this.alertaGateway = alertaGateway;
    }

    @Override
    public AlertaDomain consultaPorId(Long idAlerta) {
        return alertaGateway.buscaAlerta(idAlerta).orElseThrow(AlertaNotFoundException::new);
    }

    @Override
    public List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum) {
        List<AlertaDomain> alertaDomainList = alertaGateway.buscaTodosAlertas(idCarteira, statusAlertaEnum);

        if(alertaDomainList.isEmpty()){
            throw new AlertaNotFoundException();
        }
        return alertaDomainList;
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
