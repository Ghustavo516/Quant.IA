package com.tracker.deepvalue.application.usecase.cotacao.implementation;

import com.tracker.deepvalue.application.usecase.cotacao.CadastraCotacaoUseCase;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import com.tracker.deepvalue.domain.model.CotacaoDomain;

public class CadastraCotacaoUseCaseImpl implements CadastraCotacaoUseCase {

    private final CotacaoDomainService service;

    public CadastraCotacaoUseCaseImpl(CotacaoDomainService cotacaoDomainService) {
        this.service = cotacaoDomainService;
    }

    @Override
    public CotacaoDomain cadastraCotacao(CotacaoDomain domain) {
        return service.save(domain);
    }
}
