package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.AtualizaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.TicketDomain;

public class AtualizaTicketUseCaseImpl implements AtualizaTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public AtualizaTicketUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public void atualizaTicket(Long idTicket, String ticketName) {
        TicketDomain ticketDomain = ticketDomainService.consultaPorId(idTicket);
        ticketDomain.setNome(ticketName);
        ticketDomainService.cadastraOuAtualizaTicket(ticketDomain);
    }
}
