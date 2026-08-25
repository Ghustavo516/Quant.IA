package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

public interface EvolucaoRendaFixaService {

    EvolucaoRendaFixaDomain getId(Long id);

    EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain);

    void delete(EvolucaoRendaFixaDomain domain);
}
