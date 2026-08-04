package com.tracker.deepvalue.application.usecase.historico.implementation;

import com.tracker.deepvalue.application.usecase.historico.CadastraHistoricoUseCase;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;
import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

public class CadastraHistoricoUseCaseImpl implements CadastraHistoricoUseCase {

    private final HistoricoPrecoDomainService historicoPrecoDomainService;

    public CadastraHistoricoUseCaseImpl(HistoricoPrecoDomainService historicoPrecoDomainService) {
        this.historicoPrecoDomainService = historicoPrecoDomainService;
    }

    @Override
    public void cadastraHistorico(HistoricoPrecoDomain domain) {
        historicoPrecoDomainService.cadastraHistorico(domain);
    }
}
