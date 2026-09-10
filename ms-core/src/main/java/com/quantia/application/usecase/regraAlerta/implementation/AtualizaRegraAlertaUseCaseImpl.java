package com.quantia.application.usecase.regraAlerta.implementation;

import com.quantia.application.usecase.regraAlerta.AtualizaRegraAlertaUseCase;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import com.quantia.domain.model.RegraAlertaDomain;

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
