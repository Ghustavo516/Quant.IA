package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.EvolucaoRendaFixaRequestDto;
import com.tracker.deepValueDomain.gen.model.EvolucaoRendaFixaResponseDto;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EvolucaoRendaFixaDtoMappers {

    EvolucaoRendaFixaDtoMappers INSTANCE = Mappers.getMapper(EvolucaoRendaFixaDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativoRendaFixaDomain", ignore = true)
    EvolucaoRendaFixaDomain toEvolucaoRendaFixaDomain(EvolucaoRendaFixaRequestDto request);

    @Mapping(target = "idAtivo", source = "ativoRendaFixaDomain.id")
    EvolucaoRendaFixaResponseDto toEvolucaoRendaFixaResponseDto(EvolucaoRendaFixaDomain domain);
}
