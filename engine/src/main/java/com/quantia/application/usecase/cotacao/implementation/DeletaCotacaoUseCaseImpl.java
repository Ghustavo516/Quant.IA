package com.quantia.application.usecase.cotacao.implementation;

import com.quantia.application.usecase.cotacao.DeletaCotacaoUseCase;
import com.quantia.domain.domainService.CotacaoDomainService;
import com.quantia.domain.model.CotacaoDomain;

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
