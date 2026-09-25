package com.quantia.application.usecase.evolucaoRendaFixa.implementation;

import com.quantia.application.usecase.evolucaoRendaFixa.AtualizaEvolucaoRendaFixaUseCase;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;

public class AtualizaEvolucaoRendaFixaUseCaseImpl implements AtualizaEvolucaoRendaFixaUseCase {

    private final EvolucaoRendaFixaService service;

    public AtualizaEvolucaoRendaFixaUseCaseImpl(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        this.service = evolucaoRendaFixaService;
    }

    @Override
    public EvolucaoRendaFixaDomain atualizaEvolucaoRendaFixa(Long idEvolucaoRendaFixa, EvolucaoRendaFixaDomain domain) {

        if (idEvolucaoRendaFixa == null) {
            throw new BadRequestException("Informe uma evolução de renda fixa para continuar para a atualização");
        }

        EvolucaoRendaFixaDomain evolucaoAtual = service.getId(idEvolucaoRendaFixa);
        evolucaoAtual.setData(domain.getData());
        evolucaoAtual.setValorAtualizado(domain.getValorAtualizado());
        return service.saveOrUpdate(evolucaoAtual);
    }
}
