package com.tracker.deepvalue.application.usecase.lancamentoRendaFixa.implementation;

import com.tracker.deepvalue.application.usecase.lancamentoRendaFixa.CadastraLancamentoRendaFixaUseCase;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaFixaDomainService;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;

public class CadastraLancamentoRendaFixaUseCaseImpl implements CadastraLancamentoRendaFixaUseCase {

    private final LancamentoRendaFixaDomainService service;

    public CadastraLancamentoRendaFixaUseCaseImpl(LancamentoRendaFixaDomainService lancamentoRendaFixaDomainService) {
        this.service = lancamentoRendaFixaDomainService;
    }

    @Override
    public LancamentoRendaFixaDomain cadastraLancamentoRendaFixa(LancamentoRendaFixaDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
