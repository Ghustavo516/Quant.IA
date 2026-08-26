package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoRendaFixaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AtivoRendaFixaEntityMapper {

    AtivoRendaFixaEntity toAtivoRendaFixaEntity(AtivoRendaFixaDomain domain);

    AtivoRendaFixaDomain toAtivoRendaFixaDomain(AtivoRendaFixaEntity entity);
}
