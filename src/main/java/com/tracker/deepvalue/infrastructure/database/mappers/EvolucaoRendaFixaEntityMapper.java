package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.EvolucaoRendaFixaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EvolucaoRendaFixaEntityMapper {

    EvolucaoRendaFixaEntity toEvolucaoRendaFixaEntity(EvolucaoRendaFixaDomain domain);

    EvolucaoRendaFixaDomain toEvolucaoRendaFixaDomain(EvolucaoRendaFixaEntity entity);
}
