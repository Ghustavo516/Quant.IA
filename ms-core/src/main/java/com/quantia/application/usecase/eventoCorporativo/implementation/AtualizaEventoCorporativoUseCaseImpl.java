package com.quantia.application.usecase.eventoCorporativo.implementation;

import com.quantia.application.usecase.eventoCorporativo.AtualizaEventoCorporativoUseCase;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import com.quantia.domain.model.EventoCorporativoDomain;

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
