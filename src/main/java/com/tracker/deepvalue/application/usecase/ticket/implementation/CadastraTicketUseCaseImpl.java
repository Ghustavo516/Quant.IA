package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.CadastraTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

public class CadastraTicketUseCaseImpl implements CadastraTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public CadastraTicketUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public void cadastraTicket(AtivoDomain domain) {
        ticketDomainService.cadastraOuAtualizaTicket(domain);
    }
}
