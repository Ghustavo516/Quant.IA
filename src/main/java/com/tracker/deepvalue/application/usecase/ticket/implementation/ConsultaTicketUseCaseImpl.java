package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.ConsultaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.TicketDomain;
import org.springframework.stereotype.Service;

@Service
public class ConsultaTicketUseCaseImpl implements ConsultaTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public ConsultaTicketUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public TicketDomain consultaPorId(Long id) {
        return ticketDomainService.consultaPorId(id);
    }
}
