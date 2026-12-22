package com.quantia.infrastructure.database.mappers;

import com.quantia.domain.model.UsuarioDomain;
import com.quantia.infrastructure.database.entities.UsuarioEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UsuarioEntityMapper {

    @Mapping(target = "carteiras", ignore = true)
    @Mapping(target = "alertaDomains", ignore = true)
    UsuarioDomain toDomain(UsuarioEntity entity);

    UsuarioEntity toEntity(UsuarioDomain domain);
}
