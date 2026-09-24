package com.quantia.domain.domainService;

import com.quantia.domain.model.EventoCorporativoDomain;

import java.util.List;

public interface EventoCorporativoDomainService {

    EventoCorporativoDomain getId(Long id);

    List<EventoCorporativoDomain> getAllByAtivoId(Long idAtivo);

    EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain);

    void deleta(EventoCorporativoDomain domain);
}
