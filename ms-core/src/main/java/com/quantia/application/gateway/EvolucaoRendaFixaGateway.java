package com.quantia.application.gateway;

import com.quantia.domain.model.EvolucaoRendaFixaDomain;

import java.util.List;
import java.util.Optional;

public interface EvolucaoRendaFixaGateway {

    Optional<EvolucaoRendaFixaDomain> getEvolucaoRendaFixaById(Long idEvolucaoRendaFixa);

    List<EvolucaoRendaFixaDomain> getAllEvolucoesRendaFixaByAtivoId(Long idAtivo);

    EvolucaoRendaFixaDomain saveOrUpdateEvolucaoRendaFixa(EvolucaoRendaFixaDomain domain);

    void deleteEvolucaoRendaFixa(EvolucaoRendaFixaDomain domain);
}
