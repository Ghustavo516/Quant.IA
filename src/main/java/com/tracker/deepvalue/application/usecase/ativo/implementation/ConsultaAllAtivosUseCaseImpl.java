package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.ConsultaAllTicketsUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public class ConsultaAllAtivosUseCaseImpl implements ConsultaAllTicketsUseCase {

    private final AtivoDomainService ativoDomainService;

    public ConsultaAllAtivosUseCaseImpl(AtivoDomainService ativoDomainService) {
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public List<AtivoDomain> consultaAllAtivos() {
        return ativoDomainService.consultaAllTickets();
    }
}
