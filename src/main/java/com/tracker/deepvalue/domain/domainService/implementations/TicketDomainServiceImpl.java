package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.TicketGateway;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.exception.TicketNotFoundException;
import com.tracker.deepvalue.domain.model.TicketDomain;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketDomainServiceImpl implements TicketDomainService {

    private final TicketGateway ticketGateway;

    public TicketDomainServiceImpl(TicketGateway ticketGateway) {
        this.ticketGateway = ticketGateway;
    }

    @Override
    public TicketDomain consultaPorId(Long idTicket) {
        return ticketGateway.buscaTicket(idTicket).orElseThrow(TicketNotFoundException::new);
    }

    @Override
    public TicketDomain cadastraOuAtualizaTicket(TicketDomain domain) {
        return ticketGateway.saveOrUpdate(domain);
    }

    @Override
    public List<TicketDomain> consultaAllTickets() {
        List<TicketDomain> tickets = ticketGateway.buscaTodosTickets();

        if(tickets.isEmpty()){
            throw new TicketNotFoundException();
        }
        return tickets;
    }

    @Override
    public void deletaTicket(TicketDomain ticketDomain) {
        ticketGateway.delete(ticketDomain);
    }
}
