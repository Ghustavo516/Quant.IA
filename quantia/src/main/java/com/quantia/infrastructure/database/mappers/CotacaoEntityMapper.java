package com.quantia.infrastructure.database.mappers;

import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.database.entities.CotacaoMercadoEntity;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR, uses = {AtivoEntityMapper.class,
    DataEntityMapper.class}, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CotacaoEntityMapper {

    @Mapping(target = "ativo", source = "ativo.codigo")
    @Mapping(target = "bolsa", ignore = true)
    @Mapping(target = "fusoHorario", ignore = true)
    @Mapping(target = "unidade", ignore = true)
    CotacaoDomain toDomain(CotacaoMercadoEntity entity);
}
