package com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.implementation;

import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.ConsultaEvolucacaoRendaFixaUseCase;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

public class ConsultaEvolucacaoRendaFixaUseCaseImpl implements ConsultaEvolucacaoRendaFixaUseCase {

    private final EvolucaoRendaFixaService evolucaoRendaFixaService;

    public ConsultaEvolucacaoRendaFixaUseCaseImpl(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        this.evolucaoRendaFixaService = evolucaoRendaFixaService;
    }

    @Override
    public EvolucaoRendaFixaDomain consultaEvolucaoRendaFixa(Long id) {
        return evolucaoRendaFixaService.getId(id);
    }
}
