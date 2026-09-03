package com.quantia.application.usecase.evolucaoRendaFixa.implementation;

import com.quantia.application.usecase.evolucaoRendaFixa.DeletaEvolucaoRendaFixaUseCase;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;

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
