package com.quantia.application.usecase.eventoCorporativo.implementation;

import com.quantia.application.usecase.eventoCorporativo.ConsultaEventoCorporativoUseCase;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import com.quantia.domain.model.EventoCorporativoDomain;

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
