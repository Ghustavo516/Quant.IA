package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.ConsultaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

public class ConsultaAtivosUseCaseImpl implements ConsultaTicketUseCase {

    private final TicketDomainService ticketDomainService;

    public ConsultaAtivosUseCaseImpl(TicketDomainService ticketDomainService) {
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public AtivoDomain consultaAtivo(Long id) {
        return ticketDomainService.consultaPorId(id);
    }
}
