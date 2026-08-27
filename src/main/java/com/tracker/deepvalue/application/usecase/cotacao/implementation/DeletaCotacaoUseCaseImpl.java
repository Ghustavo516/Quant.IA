package com.tracker.deepvalue.application.usecase.cotacao.implementation;

import com.tracker.deepvalue.application.usecase.cotacao.DeletaCotacaoUseCase;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import com.tracker.deepvalue.domain.model.CotacaoDomain;

public class DeletaCotacaoUseCaseImpl implements DeletaCotacaoUseCase {

    private final CotacaoDomainService cotacaoDomainService;

    public DeletaCotacaoUseCaseImpl(CotacaoDomainService cotacaoDomainService) {
        this.cotacaoDomainService = cotacaoDomainService;
    }

    @Override
    public void deletaCotacao(Long id) {
        CotacaoDomain domain = cotacaoDomainService.getId(id);
        cotacaoDomainService.delete(domain);
    }
}
