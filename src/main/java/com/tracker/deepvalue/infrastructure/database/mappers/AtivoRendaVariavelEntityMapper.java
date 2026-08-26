package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoVariavelEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AtivoRendaVariavelEntityMapper {

    AtivoVariavelEntity toAtivoRendaVariavelEntity(AtivoVariavelDomain domain);

    AtivoVariavelDomain toAtivoRendaVariavelDomain(AtivoVariavelEntity entity);
}
