package com.tracker.deepvalue.application.usecase.historico.implementation;

import com.tracker.deepvalue.application.usecase.historico.ConsultaHistoricoUseCase;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;
import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

import java.util.Optional;

public class ConsultaHistoricoUseCaseImpl implements ConsultaHistoricoUseCase {

    private final HistoricoPrecoDomainService historicoPrecoDomainService;

    public ConsultaHistoricoUseCaseImpl(HistoricoPrecoDomainService historicoPrecoDomainService) {
        this.historicoPrecoDomainService = historicoPrecoDomainService;
    }

    @Override
    public Optional<HistoricoPrecoDomain> consultaPorId(Long id) {
        return Optional.empty();
    }
}
