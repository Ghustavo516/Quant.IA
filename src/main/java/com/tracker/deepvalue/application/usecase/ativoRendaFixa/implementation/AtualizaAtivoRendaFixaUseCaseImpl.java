package com.tracker.deepvalue.application.usecase.ativoRendaFixa.implementation;

import com.tracker.deepvalue.application.usecase.ativoRendaFixa.AtualizaAtivoRendaFixaUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoRendaFixaDomainService;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;

public class AtualizaAtivoRendaFixaUseCaseImpl implements AtualizaAtivoRendaFixaUseCase {

    private final AtivoRendaFixaDomainService ativoRendaFixaDomainService;

    public AtualizaAtivoRendaFixaUseCaseImpl(AtivoRendaFixaDomainService ativoRendaFixaDomainService) {
        this.ativoRendaFixaDomainService = ativoRendaFixaDomainService;
    }

    @Override
    public AtivoRendaFixaDomain atualizaAtivoRendaFixa(AtivoRendaFixaDomain domain) {
        return ativoRendaFixaDomainService.saveOrUpdate(domain);
    }
}
