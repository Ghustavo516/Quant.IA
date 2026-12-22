package com.quantia.infrastructure.database.mappers;

import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AtivoEntityMapper {

    @Mapping(target = "ticket", source = "codigo")
    @Mapping(target = "tipo", source = "tipoVariavelEnum")
    AtivoVariavelDomain toDomain(AtivoMercadoEntity entity);

    @Mapping(target = "codigo", source = "ticket")
    @Mapping(target = "tipoVariavelEnum", source = "tipo")
    @Mapping(target = "setor", ignore = true)
    AtivoMercadoEntity toEntity(AtivoVariavelDomain domain);
}
