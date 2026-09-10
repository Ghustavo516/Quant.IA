package com.quantia.application.usecase.lancamentoRendaFixa.implementation;

import com.quantia.application.usecase.lancamentoRendaFixa.AtualizaLancamentoRendaFixaUseCase;
import com.quantia.domain.domainService.LancamentoRendaFixaDomainService;
import com.quantia.domain.model.LancamentoRendaFixaDomain;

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
