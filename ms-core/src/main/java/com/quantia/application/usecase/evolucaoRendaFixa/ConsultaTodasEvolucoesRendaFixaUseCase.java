package com.quantia.application.usecase.evolucaoRendaFixa;

import com.quantia.domain.model.EvolucaoRendaFixaDomain;

import java.util.List;

public interface ConsultaTodasEvolucoesRendaFixaUseCase {

    List<EvolucaoRendaFixaDomain> consultaTodasEvolucoesRendaFixa(Long idAtivo);
}
