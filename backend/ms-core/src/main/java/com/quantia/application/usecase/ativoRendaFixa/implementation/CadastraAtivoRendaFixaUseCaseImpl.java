package com.quantia.application.usecase.ativoRendaFixa.implementation;

import com.quantia.application.usecase.ativoRendaFixa.CadastraAtivoRendaFixaUseCase;
import com.quantia.domain.domainService.AtivoRendaFixaDomainService;
import com.quantia.domain.model.AtivoRendaFixaDomain;

public class CadastraAtivoRendaFixaUseCaseImpl implements CadastraAtivoRendaFixaUseCase {

    private final AtivoRendaFixaDomainService service;

    public CadastraAtivoRendaFixaUseCaseImpl(AtivoRendaFixaDomainService ativoRendaFixaDomainService) {
        this.service = ativoRendaFixaDomainService;
    }

    @Override
    public AtivoRendaFixaDomain cadastraAtivoRendaFixa(AtivoRendaFixaDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
