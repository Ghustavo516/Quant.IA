package com.tracker.deepvalue.application.usecase.ativoRendaVariavel.implementation;

import com.tracker.deepvalue.application.usecase.ativoRendaVariavel.AtualizaAtivoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoRendaVariavelDomainService;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;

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
