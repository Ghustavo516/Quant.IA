package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;
import java.util.Optional;

public interface AtivoGateway {

    Optional<AtivoDomain> getId(Long id);

    List<AtivoDomain> getAll();

    AtivoDomain saveOrUpdate(AtivoDomain ativoDomain);

    void delete(AtivoDomain ativoDomain);
}
