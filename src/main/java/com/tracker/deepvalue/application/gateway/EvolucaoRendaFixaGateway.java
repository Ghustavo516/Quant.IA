package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;

import java.util.Optional;

public interface EvolucaoRendaFixaGateway {

    Optional<EvolucaoRendaFixaDomain> getId(Long id);

    EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain);

    void delete(EvolucaoRendaFixaDomain domain);
}
