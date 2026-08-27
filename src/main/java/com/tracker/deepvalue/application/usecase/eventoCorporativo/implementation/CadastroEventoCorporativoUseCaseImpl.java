package com.tracker.deepvalue.application.usecase.eventoCorporativo.implementation;

import com.tracker.deepvalue.application.usecase.eventoCorporativo.CadastroEventoCorporativoUseCase;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

public class CadastroEventoCorporativoUseCaseImpl implements CadastroEventoCorporativoUseCase {

    private final EventoCorporativoDomainService service;

    public CadastroEventoCorporativoUseCaseImpl(EventoCorporativoDomainService eventoCorporativoDomainService) {
        this.service = eventoCorporativoDomainService;
    }

    @Override
    public EventoCorporativoDomain cadastraEventoCorporativo(EventoCorporativoDomain domain) {
        return service.saveOrUpdate(domain);
    }
}
