package com.quantia.domain.domainService;

import com.quantia.domain.model.EvolucaoRendaFixaDomain;

import java.util.List;

public interface EvolucaoRendaFixaService {

    EvolucaoRendaFixaDomain getId(Long id);

    List<EvolucaoRendaFixaDomain> getAll();

    EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain);

    void delete(EvolucaoRendaFixaDomain domain);
}
