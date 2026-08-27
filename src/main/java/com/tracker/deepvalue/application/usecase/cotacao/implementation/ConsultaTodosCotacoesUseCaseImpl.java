package com.tracker.deepvalue.application.usecase.cotacao.implementation;

import com.tracker.deepvalue.application.usecase.cotacao.ConsultaTodosCotacoesUseCase;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import com.tracker.deepvalue.domain.model.CotacaoDomain;

import java.util.List;

public class ConsultaTodosCotacoesUseCaseImpl implements ConsultaTodosCotacoesUseCase {

    private final CotacaoDomainService cotacaoDomainService;

    public ConsultaTodosCotacoesUseCaseImpl(CotacaoDomainService cotacaoDomainService) {
        this.cotacaoDomainService = cotacaoDomainService;
    }

    @Override
    public List<CotacaoDomain> consultaTodasCotacoes() {
        return cotacaoDomainService.getAll();
    }
}
