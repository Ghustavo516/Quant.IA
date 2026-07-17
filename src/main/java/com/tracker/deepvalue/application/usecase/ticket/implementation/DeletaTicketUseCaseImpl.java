package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.DeletaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.TicketDomain;
import org.springframework.stereotype.Service;

@Service
public class DeletaTicketUseCaseImpl implements DeletaTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public DeletaTicketUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public void deletaTicket(Long id) {
        TicketDomain domain = ticketDomainService.consultaPorId(id);
        ticketDomainService.deletaTicket(domain);
    }
}
