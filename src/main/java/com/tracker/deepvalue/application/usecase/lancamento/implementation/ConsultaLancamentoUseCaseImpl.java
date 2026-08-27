package com.tracker.deepvalue.application.usecase.lancamento.implementation;

import com.tracker.deepvalue.application.usecase.lancamento.ConsultaLancamentoUseCase;
import com.tracker.deepvalue.domain.domainService.LancamentoDomainService;
import com.tracker.deepvalue.domain.model.LancamentoDomain;

public class ConsultaLancamentoUseCaseImpl implements ConsultaLancamentoUseCase {

    private final LancamentoDomainService lancamentoDomainService;

    public ConsultaLancamentoUseCaseImpl(LancamentoDomainService lancamentoDomainService) {
        this.lancamentoDomainService = lancamentoDomainService;
    }

    @Override
    public LancamentoDomain consultaLancamento(Long id) {
        return lancamentoDomainService.getId(id);
    }
}
