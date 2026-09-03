package com.quantia.application.usecase.ativoRendaVariavel.implementation;

import com.quantia.application.usecase.ativoRendaVariavel.CadastraAtivoRendaVariavelUseCase;
import com.quantia.domain.domainService.AtivoRendaVariavelDomainService;
import com.quantia.domain.model.AtivoVariavelDomain;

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
