package com.quantia.application.gateway;

import com.quantia.domain.model.AtivoDomain;

import java.util.List;
import java.util.Optional;

public interface AtivoGateway {

    Optional<AtivoDomain> getId(Long id);

    List<AtivoDomain> getAll();

    AtivoDomain saveOrUpdate(AtivoDomain ativoDomain);

    void delete(AtivoDomain ativoDomain);
}
