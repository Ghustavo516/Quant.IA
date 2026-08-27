package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

import java.util.List;

public interface EvolucaoRendaFixaService {

    EvolucaoRendaFixaDomain getId(Long id);

    List<EvolucaoRendaFixaDomain> getAll();

    EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain);

    void delete(EvolucaoRendaFixaDomain domain);
}
