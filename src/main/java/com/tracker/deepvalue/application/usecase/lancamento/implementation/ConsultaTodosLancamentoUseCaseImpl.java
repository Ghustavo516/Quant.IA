package com.tracker.deepvalue.application.usecase.lancamento.implementation;

import com.tracker.deepvalue.application.usecase.lancamento.ConsultaTodosLancamentoUseCase;
import com.tracker.deepvalue.domain.domainService.LancamentoDomainService;
import com.tracker.deepvalue.domain.model.LancamentoDomain;

import java.util.Objects;
import java.util.List;

public class ConsultaTodosLancamentoUseCaseImpl implements ConsultaTodosLancamentoUseCase {

    private final LancamentoDomainService lancamentoDomainService;

    public ConsultaTodosLancamentoUseCaseImpl(LancamentoDomainService lancamentoDomainService) {
        this.lancamentoDomainService = lancamentoDomainService;
    }

    @Override
    public List<LancamentoDomain> consultaTodosLancamentos(Long idCarteira) {
        return lancamentoDomainService.getAll().stream()
                .filter(domain -> domain.getCarteiraDomain() != null)
                .filter(domain -> Objects.equals(domain.getCarteiraDomain().getId(), idCarteira))
                .toList();
    }
}
