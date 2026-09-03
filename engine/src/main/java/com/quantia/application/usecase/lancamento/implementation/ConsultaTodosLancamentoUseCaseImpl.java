package com.quantia.application.usecase.lancamento.implementation;

import com.quantia.application.usecase.lancamento.ConsultaTodosLancamentoUseCase;
import com.quantia.domain.domainService.LancamentoDomainService;
import com.quantia.domain.model.LancamentoDomain;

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
