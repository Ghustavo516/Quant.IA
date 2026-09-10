package com.quantia.application.usecase.evolucaoRendaFixa.implementation;

import com.quantia.application.usecase.evolucaoRendaFixa.AtualizaEvolucaoRendaFixaUseCase;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;

public class AtualizaEvolucaoRendaFixaUseCaseImpl implements AtualizaEvolucaoRendaFixaUseCase {

    private final EvolucaoRendaFixaService service;

    public AtualizaEvolucaoRendaFixaUseCaseImpl(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        this.service = evolucaoRendaFixaService;
    }

    @Override
    public EvolucaoRendaFixaDomain atualizaEvolucaoRendaFixa(EvolucaoRendaFixaDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
