package com.tracker.deepvalue.application.usecase.lancamento.implementation;

import com.tracker.deepvalue.application.usecase.lancamento.AtualizaLancamentoUseCase;
import com.tracker.deepvalue.application.usecase.lancamentoRendaFixa.AtualizaLancamentoRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.AtualizaLancamentoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.model.LancamentoDomain;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public class AtualizaLancamentoUseCaseImpl implements AtualizaLancamentoUseCase {

    private final AtualizaLancamentoRendaFixaUseCase atualizaLancamentoRendaFixaUseCase;
    private final AtualizaLancamentoRendaVariavelUseCase atualizaLancamentoRendaVariavelUseCase;

    public AtualizaLancamentoUseCaseImpl(AtualizaLancamentoRendaFixaUseCase atualizaLancamentoRendaFixaUseCase,
                                         AtualizaLancamentoRendaVariavelUseCase atualizaLancamentoRendaVariavelUseCase) {
        this.atualizaLancamentoRendaFixaUseCase = atualizaLancamentoRendaFixaUseCase;
        this.atualizaLancamentoRendaVariavelUseCase = atualizaLancamentoRendaVariavelUseCase;
    }

    @Override
    public LancamentoDomain atualiza(Long idLancamento, LancamentoDomain domain) {
        if(domain instanceof LancamentoRendaFixaDomain rendaFixa){
            return atualizaLancamentoRendaFixaUseCase.atualizaLancamentoRendaFixa(idLancamento, rendaFixa);
        }

        if(domain instanceof LancamentoVariavelDomain rendaVariavel){
            return atualizaLancamentoRendaVariavelUseCase.atualizaLancamentoRendaVariavel(idLancamento, rendaVariavel);
        }
        throw new IllegalArgumentException("Tipo de Lancamento Invalido");
    }
}
