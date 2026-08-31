package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.RegraAlertaGateway;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import com.tracker.deepvalue.domain.exception.ResourceNotFoundException;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;

public class RegraAlertaDomainServiceImpl implements RegraAlertaDomainService {

    private final RegraAlertaGateway gateway;

    public RegraAlertaDomainServiceImpl(RegraAlertaGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public RegraAlertaDomain getId(Long id) {
        return gateway.getId(id).orElseThrow(() -> new ResourceNotFoundException("Regra de Alerta não encontrado"));
    }

    @Override
    public RegraAlertaDomain saveOrUpdate(RegraAlertaDomain domain) {
        return gateway.saveOrUpdate(domain);
    }

    @Override
    public void delete(RegraAlertaDomain domain) {
        gateway.delete(domain);
    }
}
