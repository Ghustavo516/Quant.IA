package com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.implementation;

import com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.AtualizaLancamentoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaVariavelDomainService;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public class AtualizaLancamentoRendaVariavelUseCaseImpl implements AtualizaLancamentoRendaVariavelUseCase {

    private final LancamentoRendaVariavelDomainService service;

    public AtualizaLancamentoRendaVariavelUseCaseImpl(LancamentoRendaVariavelDomainService lancamentoRendaVariavelDomainService) {
        this.service = lancamentoRendaVariavelDomainService;
    }

    @Override
    public LancamentoVariavelDomain atualizaLancamentoRendaVariavel(Long idLancamento, LancamentoVariavelDomain domain) {
        domain.setId(idLancamento);
        return service.saveOrUpdate(domain);
    }
}
