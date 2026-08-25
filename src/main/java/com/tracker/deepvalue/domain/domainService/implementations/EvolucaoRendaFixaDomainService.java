package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.EvolucaoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

public class EvolucaoRendaFixaDomainService implements EvolucaoRendaFixaService {

    private final EvolucaoRendaFixaGateway gateway;

    public EvolucaoRendaFixaDomainService(EvolucaoRendaFixaGateway evolucaoRendaFixaGateway) {
        this.gateway = evolucaoRendaFixaGateway;
    }

    @Override
    public EvolucaoRendaFixaDomain getId(Long id) {
        return gateway.getId(id).orElse(null);
    }

    @Override
    public EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain) {
        return gateway.saveOrUpdate(domain);
    }

    @Override
    public void delete(EvolucaoRendaFixaDomain domain) {
        gateway.delete(domain);
    }
}
