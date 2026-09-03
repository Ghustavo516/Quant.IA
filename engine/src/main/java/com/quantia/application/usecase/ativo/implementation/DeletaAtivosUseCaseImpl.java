package com.quantia.application.usecase.ativo.implementation;

import com.quantia.application.usecase.ativo.DeletaAtivoUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.model.AtivoDomain;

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
