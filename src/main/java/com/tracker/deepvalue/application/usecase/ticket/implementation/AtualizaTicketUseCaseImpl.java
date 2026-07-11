package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.AtualizaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;

public class AtualizaTicketUseCaseImpl implements AtualizaTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public AtualizaTicketUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public void atualizaTicket(Long idTicket) {

    }
}
