package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.DeletaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

public class DeletaAtivosUseCaseImpl implements DeletaTicketUseCase {

    private final AtivoDomainService ativoDomainService;

    public DeletaAtivosUseCaseImpl(AtivoDomainService ativoDomainService) {
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public void deletaTicket(Long id) {
        AtivoDomain domain = ativoDomainService.consultaPorId(id);
        ativoDomainService.deletaTicket(domain);
    }
}
