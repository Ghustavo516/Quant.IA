package com.quantia.application.usecase.ativoRendaVariavel.implementation;

import com.quantia.application.usecase.ativoRendaVariavel.AtualizaAtivoRendaVariavelUseCase;
import com.quantia.domain.domainService.AtivoRendaVariavelDomainService;
import com.quantia.domain.model.AtivoVariavelDomain;

public class AtualizaAtivoRendaVariavelUseCaseImpl implements AtualizaAtivoRendaVariavelUseCase {

    private final AtivoRendaVariavelDomainService service;

    public AtualizaAtivoRendaVariavelUseCaseImpl(AtivoRendaVariavelDomainService ativoRendaVariavelDomainService) {
        this.service = ativoRendaVariavelDomainService;
    }

    @Override
    public AtivoVariavelDomain atualizaAtivoRendaVariavel(AtivoVariavelDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
