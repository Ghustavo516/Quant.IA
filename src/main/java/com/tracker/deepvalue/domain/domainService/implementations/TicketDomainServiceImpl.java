package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.TicketGateway;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.exception.TicketNotFoundException;
import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public class TicketDomainServiceImpl implements TicketDomainService {

    private final TicketGateway ticketGateway;

    public TicketDomainServiceImpl(TicketGateway ticketGateway) {
        this.ticketGateway = ticketGateway;
    }

    @Override
    public AtivoDomain consultaPorId(Long idTicket) {
        return ticketGateway.buscaTicket(idTicket).orElseThrow(TicketNotFoundException::new);
    }

    @Override
    public AtivoDomain cadastraOuAtualizaTicket(AtivoDomain domain) {
        return ticketGateway.saveOrUpdate(domain);
    }

    @Override
    public List<AtivoDomain> consultaAllTickets() {
        List<AtivoDomain> tickets = ticketGateway.buscaTodosTickets();

        if(tickets.isEmpty()){
            throw new TicketNotFoundException();
        }
        return tickets;
    }

    @Override
    public void deletaTicket(AtivoDomain ativoDomain) {
        ticketGateway.delete(ativoDomain);
    }
}
