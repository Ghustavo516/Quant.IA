package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.EvolucaoRendaFixaEntity;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoRendaFixaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EvolucaoRendaFixaEntityMapper {

    @Mapping(target = "ativoRendaFixa", source = "ativoRendaFixaDomain")
    EvolucaoRendaFixaEntity toEvolucaoRendaFixaEntity(EvolucaoRendaFixaDomain domain);

    @Mapping(target = "ativoRendaFixaDomain", source = "ativoRendaFixa")
    EvolucaoRendaFixaDomain toEvolucaoRendaFixaDomain(EvolucaoRendaFixaEntity entity);

    default AtivoRendaFixaEntity map(AtivoRendaFixaDomain domain) {
        if (domain == null) {
            return null;
        }
        AtivoRendaFixaEntity entity = new AtivoRendaFixaEntity();
        entity.setId(domain.getId());
        return entity;
    }

    default AtivoRendaFixaDomain map(AtivoRendaFixaEntity entity) {
        if (entity == null) {
            return null;
        }
        AtivoRendaFixaDomain domain = new AtivoRendaFixaDomain();
        domain.setId(entity.getId());
        return domain;
    }
}
