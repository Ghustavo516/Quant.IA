package com.quantia.application.usecase.lancamento.implementation;

import com.quantia.application.usecase.lancamento.AtualizaLancamentoUseCase;
import com.quantia.application.usecase.lancamentoRendaFixa.AtualizaLancamentoRendaFixaUseCase;
import com.quantia.application.usecase.lancamentoRendaVariavel.AtualizaLancamentoRendaVariavelUseCase;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.LancamentoDomain;
import com.quantia.domain.model.LancamentoRendaFixaDomain;
import com.quantia.domain.model.LancamentoVariavelDomain;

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

        if(idLancamento == null){
            throw new BadRequestException("Informe um lancamento para prosseguir com a alteração do lançamento");
        }

        if(domain instanceof LancamentoRendaFixaDomain rendaFixa){
            return atualizaLancamentoRendaFixaUseCase.atualizaLancamentoRendaFixa(idLancamento, rendaFixa);
        }

        if(domain instanceof LancamentoVariavelDomain rendaVariavel){
            return atualizaLancamentoRendaVariavelUseCase.atualizaLancamentoRendaVariavel(idLancamento, rendaVariavel);
        }
        throw new IllegalArgumentException("Tipo de Lancamento Invalido");
    }
}
