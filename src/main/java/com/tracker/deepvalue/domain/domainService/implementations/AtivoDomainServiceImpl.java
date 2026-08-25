package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.AtivoGateway;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.exception.TicketNotFoundException;
import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public class AtivoDomainServiceImpl implements AtivoDomainService {

    private final AtivoGateway ativoGateway;

    public AtivoDomainServiceImpl(AtivoGateway ativoGateway) {
        this.ativoGateway = ativoGateway;
    }

    @Override
    public AtivoDomain consultaPorId(Long idTicket) {
        return ativoGateway.buscaTicket(idTicket).orElseThrow(TicketNotFoundException::new);
    }

    @Override
    public AtivoDomain cadastraOuAtualizaTicket(AtivoDomain domain) {
        return ativoGateway.saveOrUpdate(domain);
    }

    @Override
    public List<AtivoDomain> consultaAllTickets() {
        List<AtivoDomain> tickets = ativoGateway.buscaTodosTickets();

        if(tickets.isEmpty()){
            throw new TicketNotFoundException();
        }
        return tickets;
    }

    @Override
    public void deletaTicket(AtivoDomain ativoDomain) {
        ativoGateway.delete(ativoDomain);
    }
}
