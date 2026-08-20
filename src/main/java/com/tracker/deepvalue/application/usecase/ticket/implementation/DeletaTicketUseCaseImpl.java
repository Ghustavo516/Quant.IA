package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.DeletaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

public class DeletaTicketUseCaseImpl implements DeletaTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public DeletaTicketUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public void deletaTicket(Long id) {
        AtivoDomain domain = ticketDomainService.consultaPorId(id);
        ticketDomainService.deletaTicket(domain);
    }
}
