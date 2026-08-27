package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

import java.util.List;

public interface EventoCorporativoDomainService {

    EventoCorporativoDomain getId(Long id);

    List<EventoCorporativoDomain> getAll();

    EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain);

    void deleta(EventoCorporativoDomain domain);
}
