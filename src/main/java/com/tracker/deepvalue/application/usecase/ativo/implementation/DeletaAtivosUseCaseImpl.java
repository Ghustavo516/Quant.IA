package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.DeletaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

public class DeletaAtivosUseCaseImpl implements DeletaTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public DeletaAtivosUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public void deletaTicket(Long id) {
        AtivoDomain domain = ticketDomainService.consultaPorId(id);
        ticketDomainService.deletaTicket(domain);
    }
}
