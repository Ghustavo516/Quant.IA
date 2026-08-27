package com.tracker.deepvalue.application.usecase.eventoCorporativo.implementation;

import com.tracker.deepvalue.application.usecase.eventoCorporativo.ConsultaEventoCorporativoUseCase;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

public class ConsultaEventoCorporativoUseCaseImpl implements ConsultaEventoCorporativoUseCase {

    private final EventoCorporativoDomainService eventoCorporativoDomainService;

    public ConsultaEventoCorporativoUseCaseImpl(EventoCorporativoDomainService eventoCorporativoDomainService) {
        this.eventoCorporativoDomainService = eventoCorporativoDomainService;
    }

    @Override
    public EventoCorporativoDomain consultaEventoCorporativo(Long id) {
        return eventoCorporativoDomainService.getId(id);
    }
}
