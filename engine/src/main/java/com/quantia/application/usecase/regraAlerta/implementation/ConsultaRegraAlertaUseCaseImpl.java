package com.quantia.application.usecase.regraAlerta.implementation;

import com.quantia.application.usecase.regraAlerta.ConsultaRegraAlertaUseCase;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import com.quantia.domain.model.RegraAlertaDomain;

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
