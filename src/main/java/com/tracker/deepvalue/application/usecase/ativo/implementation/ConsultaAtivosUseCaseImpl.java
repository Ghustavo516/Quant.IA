package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.ConsultaTicketUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

public class ConsultaAtivosUseCaseImpl implements ConsultaTicketUseCase {

    private final AtivoDomainService ativoDomainService;

    public ConsultaAtivosUseCaseImpl(AtivoDomainService ativoDomainService) {
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public AtivoDomain consultaAtivo(Long id) {
        return ativoDomainService.consultaPorId(id);
    }
}
