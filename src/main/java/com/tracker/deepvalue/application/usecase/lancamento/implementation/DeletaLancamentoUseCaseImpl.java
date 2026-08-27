package com.tracker.deepvalue.application.usecase.lancamento.implementation;

import com.tracker.deepvalue.application.usecase.lancamento.DeletaLancamentoUseCase;
import com.tracker.deepvalue.domain.domainService.LancamentoDomainService;
import com.tracker.deepvalue.domain.model.LancamentoDomain;

public class DeletaLancamentoUseCaseImpl implements DeletaLancamentoUseCase {

    private final LancamentoDomainService lancamentoDomainService;

    public DeletaLancamentoUseCaseImpl(LancamentoDomainService lancamentoDomainService) {
        this.lancamentoDomainService = lancamentoDomainService;
    }

    @Override
    public void deletaLancamento(Long id) {
        LancamentoDomain domain = lancamentoDomainService.getId(id);
        lancamentoDomainService.delete(domain);
    }
}
