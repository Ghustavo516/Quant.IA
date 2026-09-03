package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.EvolucaoRendaFixaGateway;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;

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
