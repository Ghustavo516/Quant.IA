package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.EventoCorporativoGateway;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

import java.util.List;

public class EventoCorporativoDomainServiceImpl implements EventoCorporativoDomainService {

    private final EventoCorporativoGateway gateway;

    public EventoCorporativoDomainServiceImpl(EventoCorporativoGateway eventoCorporativoGateway) {
        this.gateway = eventoCorporativoGateway;
    }

    @Override
    public EventoCorporativoDomain getId(Long id) {
        return gateway.getId(id).orElse(null);
    }

    @Override
    public List<EventoCorporativoDomain> getAll() {
        return gateway.getAll();
    }

    @Override
    public EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain) {
        return gateway.saveOrUpdate(domain);
    }

    @Override
    public void deleta(EventoCorporativoDomain domain) {
        gateway.delete(domain);
    }
}
