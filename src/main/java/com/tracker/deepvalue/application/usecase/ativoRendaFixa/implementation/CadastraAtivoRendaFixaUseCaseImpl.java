package com.tracker.deepvalue.application.usecase.ativoRendaFixa.implementation;

import com.tracker.deepvalue.application.usecase.ativoRendaFixa.CadastraAtivoRendaFixaUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoRendaFixaDomainService;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;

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
