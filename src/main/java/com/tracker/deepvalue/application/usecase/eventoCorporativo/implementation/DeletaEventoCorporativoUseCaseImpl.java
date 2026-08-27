package com.tracker.deepvalue.application.usecase.eventoCorporativo.implementation;

import com.tracker.deepvalue.application.usecase.eventoCorporativo.DeletaEventoCorporativoUseCase;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

public class DeletaEventoCorporativoUseCaseImpl implements DeletaEventoCorporativoUseCase {

    private final EventoCorporativoDomainService eventoCorporativoDomainService;

    public DeletaEventoCorporativoUseCaseImpl(EventoCorporativoDomainService eventoCorporativoDomainService) {
        this.eventoCorporativoDomainService = eventoCorporativoDomainService;
    }

    @Override
    public void deletaEventoCorporativo(Long id) {
        EventoCorporativoDomain domain = eventoCorporativoDomainService.getId(id);
        eventoCorporativoDomainService.deleta(domain);
    }
}
