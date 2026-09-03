package com.quantia.application.usecase.lancamento.implementation;

import com.quantia.application.usecase.lancamento.DeletaLancamentoUseCase;
import com.quantia.domain.domainService.LancamentoDomainService;
import com.quantia.domain.model.LancamentoDomain;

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
