package com.quantia.application.usecase.evolucaoRendaFixa;

import com.quantia.domain.model.EvolucaoRendaFixaDomain;

public interface AtualizaEvolucaoRendaFixaUseCase {

    EvolucaoRendaFixaDomain atualizaEvolucaoRendaFixa(Long idEvolucaoRendaFixa, EvolucaoRendaFixaDomain domain);
}
