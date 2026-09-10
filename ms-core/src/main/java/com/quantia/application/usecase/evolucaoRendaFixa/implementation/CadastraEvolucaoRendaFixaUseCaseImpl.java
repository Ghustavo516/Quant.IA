package com.quantia.application.usecase.evolucaoRendaFixa.implementation;

import com.quantia.application.usecase.evolucaoRendaFixa.CadastraEvolucaoRendaFixaUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;

public class CadastraEvolucaoRendaFixaUseCaseImpl implements CadastraEvolucaoRendaFixaUseCase {

    private final EvolucaoRendaFixaService service;
    private final AtivoDomainService ativoDomainService;

    public CadastraEvolucaoRendaFixaUseCaseImpl(EvolucaoRendaFixaService evolucaoRendaFixaService,
                                                AtivoDomainService ativoDomainService) {
        this.service = evolucaoRendaFixaService;
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public EvolucaoRendaFixaDomain cadastraEvolucaoRendaFixa(EvolucaoRendaFixaDomain domain) {
        if (domain.getAtivoRendaFixaDomain() == null || domain.getAtivoRendaFixaDomain().getId() == null) {
            throw new BadRequestException("Ativo de renda fixa da evolucao e obrigatorio");
        }

        AtivoDomain ativo = ativoDomainService.getId(domain.getAtivoRendaFixaDomain().getId());
        if (!(ativo instanceof AtivoRendaFixaDomain ativoRendaFixa)) {
            throw new BadRequestException("Evolucao de renda fixa so pode ser cadastrada para ativo de renda fixa");
        }

        domain.setAtivoRendaFixaDomain(ativoRendaFixa);
        return service.saveOrUpdate(domain);
    }
}
