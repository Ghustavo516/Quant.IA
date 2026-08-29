package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.AtualizaAtivoUseCase;
import com.tracker.deepvalue.application.usecase.ativoRendaFixa.AtualizaAtivoRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.ativoRendaVariavel.AtualizaAtivoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;

public class AtualizaAtivoUseCaseImpl implements AtualizaAtivoUseCase {

    private final AtualizaAtivoRendaFixaUseCase atualizaAtivoRendaFixaUseCase;
    private final AtualizaAtivoRendaVariavelUseCase atualizaAtivoRendaVariavelUseCase;

    public AtualizaAtivoUseCaseImpl(AtualizaAtivoRendaFixaUseCase atualizaAtivoRendaFixaUseCase,
                                    AtualizaAtivoRendaVariavelUseCase atualizaAtivoRendaVariavelUseCase) {
        this.atualizaAtivoRendaFixaUseCase = atualizaAtivoRendaFixaUseCase;
        this.atualizaAtivoRendaVariavelUseCase = atualizaAtivoRendaVariavelUseCase;
    }

    @Override
    public AtivoDomain atualiza(AtivoDomain domain) {

        if(domain instanceof AtivoRendaFixaDomain rendaFixa){
            return atualizaAtivoRendaFixaUseCase.atualizaAtivoRendaFixa(rendaFixa);
        }
        if(domain instanceof AtivoVariavelDomain rendaVariavel){
            return atualizaAtivoRendaVariavelUseCase.atualizaAtivoRendaVariavel(rendaVariavel);
        }
        throw new IllegalArgumentException("Tipo de ativo invalido");
    }
}
