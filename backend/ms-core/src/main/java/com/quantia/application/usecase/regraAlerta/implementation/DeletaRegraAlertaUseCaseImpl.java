package com.quantia.application.usecase.regraAlerta.implementation;

import com.quantia.application.usecase.regraAlerta.DeletaRegraAlertaUseCase;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import com.quantia.domain.model.RegraAlertaDomain;

public class DeletaRegraAlertaUseCaseImpl implements DeletaRegraAlertaUseCase {

    private final RegraAlertaDomainService regraAlertaDomainService;

    public DeletaRegraAlertaUseCaseImpl(RegraAlertaDomainService regraAlertaDomainService) {
        this.regraAlertaDomainService = regraAlertaDomainService;
    }

    @Override
    public void deletaRegraAlerta(Long id) {
        RegraAlertaDomain domain = regraAlertaDomainService.getId(id);
        regraAlertaDomainService.delete(domain);
    }
}
