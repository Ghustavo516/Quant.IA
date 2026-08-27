package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.ConsultaAllAtivoUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public class ConsultaAllAtivosUseCaseImpl implements ConsultaAllAtivoUseCase {

    private final AtivoDomainService ativoDomainService;

    public ConsultaAllAtivosUseCaseImpl(AtivoDomainService ativoDomainService) {
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public List<AtivoDomain> consultaAllAtivos() {
        return ativoDomainService.getAll();
    }
}
