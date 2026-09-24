package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.AtivoRendaFixaGateway;
import com.quantia.domain.domainService.AtivoRendaFixaDomainService;
import com.quantia.domain.model.AtivoRendaFixaDomain;

public class AtivoRendaFixaDomainServiceImpl implements AtivoRendaFixaDomainService {

    private final AtivoRendaFixaGateway gateway;

    public AtivoRendaFixaDomainServiceImpl(AtivoRendaFixaGateway ativoRendaFixaGateway) {
        this.gateway = ativoRendaFixaGateway;
    }

    @Override
    public AtivoRendaFixaDomain saveOrUpdate(AtivoRendaFixaDomain domain) {
        return gateway.saveOrUpdateAtivoRendaFixa(domain);
    }
}
