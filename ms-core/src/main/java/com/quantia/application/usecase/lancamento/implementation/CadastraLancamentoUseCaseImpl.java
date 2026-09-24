package com.quantia.application.usecase.lancamento.implementation;

import com.quantia.application.usecase.lancamento.CadastraLancamentoUseCase;
import com.quantia.application.usecase.lancamentoRendaFixa.CadastraLancamentoRendaFixaUseCase;
import com.quantia.application.usecase.lancamentoRendaVariavel.CadastraLancamentoRendaVariavelUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.LancamentoDomain;
import com.quantia.domain.model.LancamentoRendaFixaDomain;
import com.quantia.domain.model.LancamentoVariavelDomain;

public class CadastraLancamentoUseCaseImpl implements CadastraLancamentoUseCase {

    private final CadastraLancamentoRendaFixaUseCase cadastraLancamentoRendaFixaUseCase;
    private final CadastraLancamentoRendaVariavelUseCase cadastraLancamentoRendaVariavelUseCase;

    public CadastraLancamentoUseCaseImpl(CadastraLancamentoRendaFixaUseCase cadastraLancamentoRendaFixaUseCase,
                                         CadastraLancamentoRendaVariavelUseCase cadastraLancamentoRendaVariavelUseCase) {
        this.cadastraLancamentoRendaFixaUseCase = cadastraLancamentoRendaFixaUseCase;
        this.cadastraLancamentoRendaVariavelUseCase = cadastraLancamentoRendaVariavelUseCase;
    }

    @Override
    public LancamentoDomain cadastra(Long idCarteira, LancamentoDomain domain) {

        if(idCarteira == null){
            throw new BadRequestException("É necessario informar uma carteira para prosseguir com cadastro de um lançamento");
        }

        if(domain instanceof LancamentoRendaFixaDomain rendaFixa){
            return cadastraLancamentoRendaFixaUseCase.cadastraLancamentoRendaFixa(idCarteira, rendaFixa);
        }

        if(domain instanceof LancamentoVariavelDomain rendaVariavel){
            return cadastraLancamentoRendaVariavelUseCase.cadastraLancamentoRendaVariavel(idCarteira, rendaVariavel);
        }
        throw new IllegalArgumentException("Tipo de lançamento invalido");
    }
}
