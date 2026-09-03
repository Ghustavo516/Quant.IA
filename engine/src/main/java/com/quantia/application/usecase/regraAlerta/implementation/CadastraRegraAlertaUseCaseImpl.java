package com.quantia.application.usecase.regraAlerta.implementation;

import com.quantia.application.usecase.regraAlerta.CadastraRegraAlertaUseCase;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import com.quantia.domain.model.RegraAlertaDomain;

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
