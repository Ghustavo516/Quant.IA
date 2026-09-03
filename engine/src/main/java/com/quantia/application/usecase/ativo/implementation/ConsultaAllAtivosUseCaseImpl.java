package com.quantia.application.usecase.ativo.implementation;

import com.quantia.application.usecase.ativo.ConsultaAllAtivoUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.model.AtivoDomain;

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
