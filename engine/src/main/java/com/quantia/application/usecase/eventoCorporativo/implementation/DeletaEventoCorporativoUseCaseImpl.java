package com.quantia.application.usecase.eventoCorporativo.implementation;

import com.quantia.application.usecase.eventoCorporativo.DeletaEventoCorporativoUseCase;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import com.quantia.domain.model.EventoCorporativoDomain;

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
