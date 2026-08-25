package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.AtivoGateway;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.exception.TicketNotFoundException;
import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public class AtivoDomainServiceImpl implements AtivoDomainService {

    private final AtivoGateway gateway;

    public AtivoDomainServiceImpl(AtivoGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public AtivoDomain getId(Long id) {
        return gateway.buscaTicket(id).orElse(null);
    }

    @Override
    public List<AtivoDomain> getAll() {
        return gateway.buscaTodosTickets();
    }

    @Override
    public void delete(AtivoDomain domain) {
        gateway.delete(domain);
    }
}
