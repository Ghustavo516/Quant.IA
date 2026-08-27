package com.tracker.deepvalue.application.usecase.cotacao.implementation;

import com.tracker.deepvalue.application.usecase.cotacao.ConsultaCotacaoUseCase;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import com.tracker.deepvalue.domain.model.CotacaoDomain;

public class ConsultaCotacaoUseCaseImpl implements ConsultaCotacaoUseCase {

    private final CotacaoDomainService cotacaoDomainService;

    public ConsultaCotacaoUseCaseImpl(CotacaoDomainService cotacaoDomainService) {
        this.cotacaoDomainService = cotacaoDomainService;
    }

    @Override
    public CotacaoDomain consultaCotacao(Long id) {
        return cotacaoDomainService.getId(id);
    }
}
