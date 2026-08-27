package com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.implementation;

import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.AtualizaEvolucaoRendaFixaUseCase;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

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
