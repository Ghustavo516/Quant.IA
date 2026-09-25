package com.quantia.application.usecase.evolucaoRendaFixa.implementation;

import com.quantia.application.usecase.evolucaoRendaFixa.ConsultaTodasEvolucoesRendaFixaUseCase;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;

import java.util.List;

public class ConsultaTodasEvolucoesRendaFixaUseCaseImpl implements ConsultaTodasEvolucoesRendaFixaUseCase {

    private final EvolucaoRendaFixaService evolucaoRendaFixaService;

    public ConsultaTodasEvolucoesRendaFixaUseCaseImpl(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        this.evolucaoRendaFixaService = evolucaoRendaFixaService;
    }

    @Override
    public List<EvolucaoRendaFixaDomain> consultaTodasEvolucoesRendaFixa(Long idAtivo) {
        if (idAtivo == null) {
            throw new BadRequestException("Informe um ativo para consultar suas evoluções");
        }
        return evolucaoRendaFixaService.getAllByAtivoId(idAtivo);
    }
}
