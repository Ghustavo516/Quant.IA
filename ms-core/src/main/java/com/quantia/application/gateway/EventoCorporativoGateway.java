package com.quantia.application.gateway;

import com.quantia.domain.model.EventoCorporativoDomain;

import java.util.List;
import java.util.Optional;

public interface EventoCorporativoGateway {

    Optional<EventoCorporativoDomain> getId(Long id);

    List<EventoCorporativoDomain> getAll();

    EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain);

    void delete(EventoCorporativoDomain domain);
}
