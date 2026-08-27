package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

import java.util.List;
import java.util.Optional;

public interface EvolucaoRendaFixaGateway {

    Optional<EvolucaoRendaFixaDomain> getId(Long id);

    List<EvolucaoRendaFixaDomain> getAll();

    EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain);

    void delete(EvolucaoRendaFixaDomain domain);
}
