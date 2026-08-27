package com.tracker.deepvalue.application.usecase.regraAlerta.implementation;

import com.tracker.deepvalue.application.usecase.regraAlerta.AtualizaRegraAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;

public class AtualizaRegraAlertaUseCaseImpl implements AtualizaRegraAlertaUseCase {

    private final RegraAlertaDomainService service;

    public AtualizaRegraAlertaUseCaseImpl(RegraAlertaDomainService regraAlertaDomainService) {
        this.service = regraAlertaDomainService;
    }

    @Override
    public RegraAlertaDomain atualizaRegraAlerta(RegraAlertaDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
