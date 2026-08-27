package com.tracker.deepvalue.application.usecase.regraAlerta.implementation;

import com.tracker.deepvalue.application.usecase.regraAlerta.CadastraRegraAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;

public class CadastraRegraAlertaUseCaseImpl implements CadastraRegraAlertaUseCase {

    private final RegraAlertaDomainService service;

    public CadastraRegraAlertaUseCaseImpl(RegraAlertaDomainService regraAlertaDomainService) {
        this.service = regraAlertaDomainService;
    }

    @Override
    public RegraAlertaDomain cadastraRegraAlerta(RegraAlertaDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
