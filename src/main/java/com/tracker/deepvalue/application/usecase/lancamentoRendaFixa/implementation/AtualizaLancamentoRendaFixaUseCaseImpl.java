package com.tracker.deepvalue.application.usecase.lancamentoRendaFixa.implementation;

import com.tracker.deepvalue.application.usecase.lancamentoRendaFixa.AtualizaLancamentoRendaFixaUseCase;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaFixaDomainService;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;

public class AtualizaLancamentoRendaFixaUseCaseImpl implements AtualizaLancamentoRendaFixaUseCase {

    private final LancamentoRendaFixaDomainService service;

    public AtualizaLancamentoRendaFixaUseCaseImpl(LancamentoRendaFixaDomainService lancamentoRendaFixaDomainService) {
        this.service = lancamentoRendaFixaDomainService;
    }

    @Override
    public LancamentoRendaFixaDomain atualizaLancamentoRendaFixa(Long idLancamento, LancamentoRendaFixaDomain domain) {
        domain.setId(idLancamento);
        return service.saveOrUpdate(domain);
    }
}
