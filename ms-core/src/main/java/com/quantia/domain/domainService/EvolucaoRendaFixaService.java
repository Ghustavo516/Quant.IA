package com.quantia.domain.domainService;

import com.quantia.domain.model.EvolucaoRendaFixaDomain;

import java.util.List;

public interface EvolucaoRendaFixaService {

    EvolucaoRendaFixaDomain getId(Long id);

    List<EvolucaoRendaFixaDomain> getAllByAtivoId(Long idAtivo);

    EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain);

    void delete(EvolucaoRendaFixaDomain domain);
}
