package com.quantia.application.usecase.eventoCorporativo.implementation;

import com.quantia.application.usecase.eventoCorporativo.ConsultaTodosEventosCorporativosUseCase;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import com.quantia.domain.model.EventoCorporativoDomain;

import java.util.List;

public class ConsultaTodosEventosCorporativosUseCaseImpl implements ConsultaTodosEventosCorporativosUseCase {

    private final EventoCorporativoDomainService eventoCorporativoDomainService;

    public ConsultaTodosEventosCorporativosUseCaseImpl(EventoCorporativoDomainService eventoCorporativoDomainService) {
        this.eventoCorporativoDomainService = eventoCorporativoDomainService;
    }

    @Override
    public List<EventoCorporativoDomain> consultaTodosEventosCorporativos() {
        return eventoCorporativoDomainService.getAll();
    }
}
