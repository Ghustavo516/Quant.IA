package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.EvolucaoRendaFixaRequestDto;
import com.tracker.deepValueDomain.gen.model.EvolucaoRendaFixaResponseDto;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.EvolucaoRendaFixaDtoMappers;

public class EvolucaoRendaFixaPresenters {

    public static EvolucaoRendaFixaDomain toEvolucaoRendaFixaDomain(EvolucaoRendaFixaRequestDto evolucaoRendaFixaRequestDto){
        return EvolucaoRendaFixaDtoMappers.INSTANCE.toEvolucaoRendaFixaDomain(evolucaoRendaFixaRequestDto);
    }

    public static EvolucaoRendaFixaResponseDto toEvolucaoRendaFixaResponseDto(EvolucaoRendaFixaDomain domain){
        return EvolucaoRendaFixaDtoMappers.INSTANCE.toEvolucaoRendaFixaResponseDto(domain);
    }
}
