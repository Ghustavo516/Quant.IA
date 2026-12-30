package com.quantia.infrastructure.database.mappers;

import com.quantia.domain.model.AlertaDomain;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        uses = {AtivoEntityMapper.class,
            DataEntityMapper.class},
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AlertaEntityMapper {

    AlertaDomain toDomain(AlertaUsuarioEntity entity);
}
