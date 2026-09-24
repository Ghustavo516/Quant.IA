package com.quantia.application.usecase.lancamento.implementation;

import com.quantia.application.usecase.lancamento.ConsultaTodosLancamentoUseCase;
import com.quantia.domain.domainService.LancamentoDomainService;
import com.quantia.domain.exception.BadRequestException;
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

        if(idCarteira == null){
            throw new BadRequestException("É necessario informar uma carteira para prosseguir com a consulta de " +
                    "todos os lançamento vinculados a carteira");
        }

        return lancamentoDomainService.getAll().stream()
                .filter(domain -> domain.getCarteiraDomain() != null)
                .filter(domain -> Objects.equals(domain.getCarteiraDomain().getId(), idCarteira))
                .toList();
    }
}
