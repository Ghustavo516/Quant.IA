package com.tracker.deepvalue.application.usecase.historico.implementation;

import com.tracker.deepvalue.application.usecase.historico.DeletaHistoricoUseCase;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;

public class DeletaHistoricoUseCaseImpl implements DeletaHistoricoUseCase {

    private final HistoricoPrecoDomainService historicoPrecoDomainService;

    public DeletaHistoricoUseCaseImpl(HistoricoPrecoDomainService historicoPrecoDomainService) {
        this.historicoPrecoDomainService = historicoPrecoDomainService;
    }

    @Override
    public void deletaHistorico(Long id) {
        historicoPrecoDomainService.deletaHistorico(id);
    }
}
