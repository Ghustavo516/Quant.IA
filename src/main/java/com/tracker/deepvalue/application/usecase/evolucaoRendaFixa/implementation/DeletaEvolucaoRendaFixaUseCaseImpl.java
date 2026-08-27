package com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.implementation;

import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.DeletaEvolucaoRendaFixaUseCase;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

public class DeletaEvolucaoRendaFixaUseCaseImpl implements DeletaEvolucaoRendaFixaUseCase {

    private final EvolucaoRendaFixaService evolucaoRendaFixaService;

    public DeletaEvolucaoRendaFixaUseCaseImpl(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        this.evolucaoRendaFixaService = evolucaoRendaFixaService;
    }

    @Override
    public void deletaEvolucaoRendaFixa(Long id) {
        EvolucaoRendaFixaDomain domain = evolucaoRendaFixaService.getId(id);
        evolucaoRendaFixaService.delete(domain);
    }
}
