package com.quantia.application.usecase.lancamentoRendaVariavel.implementation;

import com.quantia.application.usecase.lancamentoRendaVariavel.AtualizaLancamentoRendaVariavelUseCase;
import com.quantia.domain.domainService.LancamentoRendaVariavelDomainService;
import com.quantia.domain.model.LancamentoVariavelDomain;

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
