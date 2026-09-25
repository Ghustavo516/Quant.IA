package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.EventoCorporativoGateway;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.EventoCorporativoDomain;

import java.util.List;

public class EventoCorporativoDomainServiceImpl implements EventoCorporativoDomainService {

    private final EventoCorporativoGateway gateway;

    public EventoCorporativoDomainServiceImpl(EventoCorporativoGateway eventoCorporativoGateway) {
        this.gateway = eventoCorporativoGateway;
    }

    @Override
    public EventoCorporativoDomain getId(Long id) {
        return gateway.getEventoCorporativoById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento Corporativo não encontrado"));
    }

    @Override
    public List<EventoCorporativoDomain> getAllByAtivoId(Long idAtivo) {
        return gateway.getAllEventosCorporativosByAtivoId(idAtivo);
    }

    @Override
    public EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain) {
        return gateway.saveOrUpdateEventoCorporativo(domain);
    }

    @Override
    public void deleta(EventoCorporativoDomain domain) {
        gateway.deleteEventoCorporativo(domain);
    }
}
