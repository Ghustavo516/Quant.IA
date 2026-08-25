package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

import java.util.Optional;

public interface EventoCorporativoGateway {

    Optional<EventoCorporativoDomain> getId(Long id);

    EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain);

    void delete(EventoCorporativoDomain domain);
}
