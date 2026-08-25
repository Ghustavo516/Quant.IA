package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.AtivoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.AtivoRendaFixaDomainService;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;

public class AtivoRendaFixaDomainServiceImpl implements AtivoRendaFixaDomainService {

    private final AtivoRendaFixaGateway ativoRendaFixaGateway;

    public AtivoRendaFixaDomainServiceImpl(AtivoRendaFixaGateway ativoRendaFixaGateway) {
        this.ativoRendaFixaGateway = ativoRendaFixaGateway;
    }

    @Override
    public AtivoRendaFixaDomain saveOrUpdate(AtivoRendaFixaDomain domain) {
        return null;
    }
}
