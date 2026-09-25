package com.quantia.application.usecase.ativoRendaFixa.implementation;

import com.quantia.application.usecase.ativoRendaFixa.AtualizaAtivoRendaFixaUseCase;
import com.quantia.domain.domainService.AtivoRendaFixaDomainService;
import com.quantia.domain.model.AtivoRendaFixaDomain;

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
