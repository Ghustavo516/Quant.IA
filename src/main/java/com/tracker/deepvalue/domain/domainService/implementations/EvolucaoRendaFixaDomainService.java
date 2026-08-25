package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.EvolucaoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

public class EvolucaoRendaFixaDomainService implements EvolucaoRendaFixaService {

    private final EvolucaoRendaFixaGateway evolucaoRendaFixaGateway;

    public EvolucaoRendaFixaDomainService(EvolucaoRendaFixaGateway evolucaoRendaFixaGateway) {
        this.evolucaoRendaFixaGateway = evolucaoRendaFixaGateway;
    }

    @Override
    public EvolucaoRendaFixaDomain getId(Long id) {
        return null;
    }

    @Override
    public EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain) {
        return null;
    }

    @Override
    public void delete(EvolucaoRendaFixaDomain domain) {

    }
}
