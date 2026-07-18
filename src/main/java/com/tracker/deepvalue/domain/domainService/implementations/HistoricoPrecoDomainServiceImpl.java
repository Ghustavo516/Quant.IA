package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.HistoricoPrecoGateway;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;
import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

public class HistoricoPrecoDomainServiceImpl implements HistoricoPrecoDomainService {

    private final HistoricoPrecoGateway historicoPrecoGateway;

    public HistoricoPrecoDomainServiceImpl(HistoricoPrecoGateway historicoPrecoGateway) {
        this.historicoPrecoGateway = historicoPrecoGateway;
    }

    @Override
    public HistoricoPrecoDomain consultaPorId(Long idHistorico) {
        return null;
    }

    @Override
    public HistoricoPrecoDomain cadastraHistorico(HistoricoPrecoDomain domain) {
        return null;
    }

    @Override
    public void deletaHistorico(Long idHistorico) {

    }
}
