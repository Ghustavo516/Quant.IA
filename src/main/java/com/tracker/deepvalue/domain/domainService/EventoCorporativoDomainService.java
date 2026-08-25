package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

public interface EventoCorporativoDomainService {

    EventoCorporativoDomain getId(Long id);

    EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain);

    void deleta(EventoCorporativoDomain domain);
}
