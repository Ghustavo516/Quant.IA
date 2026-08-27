package com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.implementation;

import com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.CadastraLancamentoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaVariavelDomainService;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public class CadastraLancamentoRendaVariavelUseCaseImpl implements CadastraLancamentoRendaVariavelUseCase {

    private final LancamentoRendaVariavelDomainService service;

    public CadastraLancamentoRendaVariavelUseCaseImpl(LancamentoRendaVariavelDomainService lancamentoRendaVariavelDomainService) {
        this.service = lancamentoRendaVariavelDomainService;
    }

    @Override
    public LancamentoVariavelDomain cadastraLancamentoRendaVariavel(LancamentoVariavelDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
