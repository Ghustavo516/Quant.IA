package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

import java.util.Optional;

public interface HistoricoPrecoGateway {

    Optional<HistoricoPrecoDomain> findById(Long id);

    void save(HistoricoPrecoDomain domain);

    void delete(HistoricoPrecoDomain domain);
}
