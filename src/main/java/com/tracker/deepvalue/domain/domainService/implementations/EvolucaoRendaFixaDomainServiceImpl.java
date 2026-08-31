package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.EvolucaoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import com.tracker.deepvalue.domain.exception.ResourceNotFoundException;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

import java.util.List;

public class EvolucaoRendaFixaDomainServiceImpl implements EvolucaoRendaFixaService {

    private final EvolucaoRendaFixaGateway gateway;

    public EvolucaoRendaFixaDomainServiceImpl(EvolucaoRendaFixaGateway evolucaoRendaFixaGateway) {
        this.gateway = evolucaoRendaFixaGateway;
    }

    @Override
    public EvolucaoRendaFixaDomain getId(Long id) {
        return gateway.getId(id).orElseThrow(() -> new ResourceNotFoundException("Evolução de Renda fixa não encontrada"));
    }

    @Override
    public List<EvolucaoRendaFixaDomain> getAll() {
        return gateway.getAll();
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
