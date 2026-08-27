package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.DeletaAtivoUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

public class DeletaAtivosUseCaseImpl implements DeletaAtivoUseCase {

    private final AtivoDomainService ativoDomainService;

    public DeletaAtivosUseCaseImpl(AtivoDomainService ativoDomainService) {
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public void deletaTicket(Long id) {
        AtivoDomain domain = ativoDomainService.getId(id);
        ativoDomainService.delete(domain);
    }
}
