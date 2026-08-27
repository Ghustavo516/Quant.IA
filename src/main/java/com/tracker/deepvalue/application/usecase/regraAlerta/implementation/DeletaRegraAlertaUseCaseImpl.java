package com.tracker.deepvalue.application.usecase.regraAlerta.implementation;

import com.tracker.deepvalue.application.usecase.regraAlerta.DeletaRegraAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;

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
