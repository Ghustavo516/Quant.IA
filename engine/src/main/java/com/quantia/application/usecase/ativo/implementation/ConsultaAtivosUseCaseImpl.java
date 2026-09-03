package com.quantia.application.usecase.ativo.implementation;

import com.quantia.application.usecase.ativo.ConsultaAtivoUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.model.AtivoDomain;

public class ConsultaAtivosUseCaseImpl implements ConsultaAtivoUseCase {

    private final AtivoDomainService ativoDomainService;

    public ConsultaAtivosUseCaseImpl(AtivoDomainService ativoDomainService) {
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public AtivoDomain consultaAtivo(Long id) {
        return ativoDomainService.getId(id);
    }
}
