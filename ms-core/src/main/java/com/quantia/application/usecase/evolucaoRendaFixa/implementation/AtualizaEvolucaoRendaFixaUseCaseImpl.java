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

        if(idEvolucaoRendaFixa == null){
            throw new BadRequestException("Informe uma evolução de renda fixa para continuar para a atualização");
        }
        EvolucaoRendaFixaDomain evolucaoDomain = service.getId(idEvolucaoRendaFixa);

        if(evolucaoDomain != null){
            return service.saveOrUpdate(domain);
        }
        throw new BadRequestException("Evolução de renda fixa não encontrada");
    }
}
