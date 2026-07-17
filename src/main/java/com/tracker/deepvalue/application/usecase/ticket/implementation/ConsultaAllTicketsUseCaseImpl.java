package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.ConsultaAllTicketsUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.TicketDomain;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsultaAllTicketsUseCaseImpl implements ConsultaAllTicketsUseCase {

    private final TicketDomainService ticketDomainService;

    public ConsultaAllTicketsUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public List<TicketDomain> consusltaAllTickets() {
        return ticketDomainService.consultaAllTickets();
    }
}
