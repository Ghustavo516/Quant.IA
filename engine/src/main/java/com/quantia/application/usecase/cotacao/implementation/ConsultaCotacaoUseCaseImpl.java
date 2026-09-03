package com.quantia.application.usecase.cotacao.implementation;

import com.quantia.application.usecase.cotacao.ConsultaCotacaoUseCase;
import com.quantia.domain.domainService.CotacaoDomainService;
import com.quantia.domain.model.CotacaoDomain;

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
