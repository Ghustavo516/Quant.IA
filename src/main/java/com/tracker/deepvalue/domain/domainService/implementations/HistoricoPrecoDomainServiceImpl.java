package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.HistoricoPrecoGateway;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;
import com.tracker.deepvalue.domain.exception.HistoricoPrecoNotFoundException;
import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

import java.time.LocalDateTime;
import java.util.List;

public class HistoricoPrecoDomainServiceImpl implements HistoricoPrecoDomainService {

    private final HistoricoPrecoGateway historicoPrecoGateway;

    public HistoricoPrecoDomainServiceImpl(HistoricoPrecoGateway historicoPrecoGateway) {
        this.historicoPrecoGateway = historicoPrecoGateway;
    }

    @Override
    public HistoricoPrecoDomain consultaPorId(Long idHistorico) {
        return historicoPrecoGateway.findById(idHistorico)
                .orElseThrow(HistoricoPrecoNotFoundException::new);
    }

    @Override
    public List<HistoricoPrecoDomain> consultaPorTicket(Long idTicket, LocalDateTime dataInicio, LocalDateTime dataFim) {
        return historicoPrecoGateway.findByTicketId(idTicket, dataInicio, dataFim);
    }

    @Override
    public HistoricoPrecoDomain cadastraHistorico(HistoricoPrecoDomain domain) {
        return historicoPrecoGateway.save(domain);
    }

    @Override
    public void deletaHistorico(Long idHistorico) {
        HistoricoPrecoDomain domain = consultaPorId(idHistorico);
        historicoPrecoGateway.delete(domain);
    }
}
