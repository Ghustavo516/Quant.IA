package com.quantia.application.usecase.evolucaoRendaFixa.implementation;

import com.quantia.application.usecase.evolucaoRendaFixa.ConsultaEvolucacaoRendaFixaUseCase;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;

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
