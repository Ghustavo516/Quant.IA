package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.RegraAlertaGateway;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.RegraAlertaDomain;

public class RegraAlertaDomainServiceImpl implements RegraAlertaDomainService {

    private final RegraAlertaGateway gateway;

    public RegraAlertaDomainServiceImpl(RegraAlertaGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public RegraAlertaDomain getId(Long id) {
        return gateway.getRegraAlertaById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Regra de Alerta não encontrado"));
    }

    @Override
    public RegraAlertaDomain saveOrUpdate(RegraAlertaDomain domain) {
        return gateway.saveOrUpdateRegraAlerta(domain);
    }

    @Override
    public void delete(RegraAlertaDomain domain) {
        gateway.deleteRegraAlerta(domain);
    }
}
