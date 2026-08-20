package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.ConsultaAllTicketsUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public class ConsultaAllTicketsUseCaseImpl implements ConsultaAllTicketsUseCase {

    private final TicketDomainService ticketDomainService;

    public ConsultaAllTicketsUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public List<AtivoDomain> consusltaAllTickets() {
        return ticketDomainService.consultaAllTickets();
    }
}
