package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.AtivoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.AtivoRendaFixaDomainService;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;

public class AtivoRendaFixaDomainServiceImpl implements AtivoRendaFixaDomainService {

    private final AtivoRendaFixaGateway gateway;

    public AtivoRendaFixaDomainServiceImpl(AtivoRendaFixaGateway ativoRendaFixaGateway) {
        this.gateway = ativoRendaFixaGateway;
    }

    @Override
    public AtivoRendaFixaDomain saveOrUpdate(AtivoRendaFixaDomain domain) {
        return gateway.saveOrUpdate(domain);
    }
}
