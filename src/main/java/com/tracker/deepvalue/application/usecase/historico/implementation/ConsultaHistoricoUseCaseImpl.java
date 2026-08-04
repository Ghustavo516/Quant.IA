package com.tracker.deepvalue.application.usecase.historico.implementation;

import com.tracker.deepvalue.application.usecase.historico.ConsultaHistoricoUseCase;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

import java.time.LocalDateTime;
import java.util.List;

public class ConsultaHistoricoUseCaseImpl implements ConsultaHistoricoUseCase {

    private final HistoricoPrecoDomainService historicoPrecoDomainService;
    private final TicketDomainService ticketDomainService;

    public ConsultaHistoricoUseCaseImpl(HistoricoPrecoDomainService historicoPrecoDomainService,
                                        TicketDomainService ticketDomainService) {
        this.historicoPrecoDomainService = historicoPrecoDomainService;
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public HistoricoPrecoDomain consultaPorId(Long id) {
        return historicoPrecoDomainService.consultaPorId(id);
    }

    @Override
    public List<HistoricoPrecoDomain> consultaPorTicket(Long idTicket, LocalDateTime dataInicio, LocalDateTime dataFim) {
        ticketDomainService.consultaPorId(idTicket);
        return historicoPrecoDomainService.consultaPorTicket(idTicket, dataInicio, dataFim);
    }
}
