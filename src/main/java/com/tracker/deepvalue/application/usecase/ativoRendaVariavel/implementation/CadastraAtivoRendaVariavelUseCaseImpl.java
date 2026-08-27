package com.tracker.deepvalue.application.usecase.ativoRendaVariavel.implementation;

import com.tracker.deepvalue.application.usecase.ativoRendaVariavel.CadastraAtivoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoRendaVariavelDomainService;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;

public class CadastraAtivoRendaVariavelUseCaseImpl implements CadastraAtivoRendaVariavelUseCase {

    private final AtivoRendaVariavelDomainService service;

    public CadastraAtivoRendaVariavelUseCaseImpl(AtivoRendaVariavelDomainService ativoRendaVariavelDomainService) {
        this.service = ativoRendaVariavelDomainService;
    }

    @Override
    public AtivoVariavelDomain cadastraAtivoRendaVariavel(AtivoVariavelDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
