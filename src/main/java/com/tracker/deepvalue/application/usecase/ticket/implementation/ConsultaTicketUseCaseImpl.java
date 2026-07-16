package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.ConsultaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.TicketDomain;

import java.util.Optional;

public class ConsultaTicketUseCaseImpl implements ConsultaTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public ConsultaTicketUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public Optional<TicketDomain> consultaPorId(Long id) {
        return Optional.ofNullable(ticketDomainService.consultaPorId(id));
    }
}
