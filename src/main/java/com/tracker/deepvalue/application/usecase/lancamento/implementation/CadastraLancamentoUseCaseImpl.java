package com.tracker.deepvalue.application.usecase.lancamento.implementation;

import com.tracker.deepvalue.application.usecase.lancamento.CadastraLancamentoUseCase;
import com.tracker.deepvalue.application.usecase.lancamentoRendaFixa.CadastraLancamentoRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.CadastraLancamentoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.model.LancamentoDomain;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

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

        if(domain instanceof LancamentoRendaFixaDomain rendaFixa){
            return cadastraLancamentoRendaFixaUseCase.cadastraLancamentoRendaFixa(idCarteira, rendaFixa);
        }

        if(domain instanceof LancamentoVariavelDomain rendaVariavel){
            return cadastraLancamentoRendaVariavelUseCase.cadastraLancamentoRendaVariavel(idCarteira, rendaVariavel);
        }
        throw new IllegalArgumentException("Tipo de lançamento invalido");
    }
}
