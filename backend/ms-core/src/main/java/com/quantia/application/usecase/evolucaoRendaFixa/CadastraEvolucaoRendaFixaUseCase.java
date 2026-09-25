package com.quantia.application.usecase.evolucaoRendaFixa;

import com.quantia.domain.model.EvolucaoRendaFixaDomain;

public interface CadastraEvolucaoRendaFixaUseCase {

    EvolucaoRendaFixaDomain cadastraEvolucaoRendaFixa(Long idAtivo, EvolucaoRendaFixaDomain domain);
}
