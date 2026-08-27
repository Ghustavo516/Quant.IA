package com.tracker.deepvalue.application.usecase.eventoCorporativo.implementation;

import com.tracker.deepvalue.application.usecase.eventoCorporativo.AtualizaEventoCorporativoUseCase;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

public class AtualizaEventoCorporativoUseCaseImpl implements AtualizaEventoCorporativoUseCase {

    private final EventoCorporativoDomainService service;

    public AtualizaEventoCorporativoUseCaseImpl(EventoCorporativoDomainService eventoCorporativoDomainService) {
        this.service = eventoCorporativoDomainService;
    }

    @Override
    public EventoCorporativoDomain atualizaEventoCorporativo(EventoCorporativoDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
