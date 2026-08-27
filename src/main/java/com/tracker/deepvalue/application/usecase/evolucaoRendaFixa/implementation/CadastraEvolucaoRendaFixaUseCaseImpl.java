package com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.implementation;

import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.CadastraEvolucaoRendaFixaUseCase;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

public class CadastraEvolucaoRendaFixaUseCaseImpl implements CadastraEvolucaoRendaFixaUseCase {

    private final EvolucaoRendaFixaService service;

    public CadastraEvolucaoRendaFixaUseCaseImpl(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        this.service = evolucaoRendaFixaService;
    }

    @Override
    public EvolucaoRendaFixaDomain cadastraEvolucaoRendaFixa(EvolucaoRendaFixaDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
