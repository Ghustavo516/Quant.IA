package com.tracker.deepvalue.application.usecase.regraAlerta.implementation;

import com.tracker.deepvalue.application.usecase.regraAlerta.ConsultaRegraAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;

public class ConsultaRegraAlertaUseCaseImpl implements ConsultaRegraAlertaUseCase {

    private final RegraAlertaDomainService regraAlertaDomainService;

    public ConsultaRegraAlertaUseCaseImpl(RegraAlertaDomainService regraAlertaDomainService) {
        this.regraAlertaDomainService = regraAlertaDomainService;
    }

    @Override
    public RegraAlertaDomain consultaRegraAlerta(Long id) {
        return regraAlertaDomainService.getId(id);
    }
}
