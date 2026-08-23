package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.ConsultaAllTicketsUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public class ConsultaAllAtivosUseCaseImpl implements ConsultaAllTicketsUseCase {

    private final TicketDomainService ticketDomainService;

    public ConsultaAllAtivosUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public List<AtivoDomain> consultaAllAtivos() {
        return ticketDomainService.consultaAllTickets();
    }
}
