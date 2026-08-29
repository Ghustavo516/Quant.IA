package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.CadastraAtivoUseCase;
import com.tracker.deepvalue.application.usecase.ativoRendaFixa.CadastraAtivoRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.ativoRendaVariavel.CadastraAtivoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;

public class CadastraAtivoUseCaseImpl implements CadastraAtivoUseCase {

    private final CadastraAtivoRendaFixaUseCase cadastraAtivoRendaFixaUseCase;
    private final CadastraAtivoRendaVariavelUseCase cadastraAtivoRendaVariavelUseCase;

    public CadastraAtivoUseCaseImpl(CadastraAtivoRendaFixaUseCase cadastraAtivoRendaFixaUseCase,
                                    CadastraAtivoRendaVariavelUseCase cadastraAtivoRendaVariavelUseCase) {
        this.cadastraAtivoRendaFixaUseCase = cadastraAtivoRendaFixaUseCase;
        this.cadastraAtivoRendaVariavelUseCase = cadastraAtivoRendaVariavelUseCase;
    }

    @Override
    public AtivoDomain cadastraAtivo(AtivoDomain domain) {

        if(domain instanceof AtivoRendaFixaDomain rendaFixa){
            return cadastraAtivoRendaFixaUseCase.cadastraAtivoRendaFixa(rendaFixa);
        }

        if(domain instanceof AtivoVariavelDomain rendaVariavel){
            return cadastraAtivoRendaVariavelUseCase.cadastraAtivoRendaVariavel(rendaVariavel);
        }
        throw new IllegalArgumentException("Tipo de ativo invalído");
    }
}
