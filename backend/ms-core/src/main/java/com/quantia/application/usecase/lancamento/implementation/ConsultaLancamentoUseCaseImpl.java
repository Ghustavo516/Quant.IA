package com.quantia.application.usecase.lancamento.implementation;

import com.quantia.application.usecase.lancamento.ConsultaLancamentoUseCase;
import com.quantia.domain.domainService.LancamentoDomainService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.LancamentoDomain;

public class ConsultaLancamentoUseCaseImpl implements ConsultaLancamentoUseCase {

    private final LancamentoDomainService lancamentoDomainService;

    public ConsultaLancamentoUseCaseImpl(LancamentoDomainService lancamentoDomainService) {
        this.lancamentoDomainService = lancamentoDomainService;
    }

    @Override
    public LancamentoDomain consultaLancamento(Long idLancamento) {

        if(idLancamento == null){
            throw new BadRequestException("É necessario informar uma id para prosseguir com a consulta de um lançamento");
        }
        return lancamentoDomainService.getId(idLancamento);
    }
}
