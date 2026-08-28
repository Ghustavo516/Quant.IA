package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoRendaFixaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LancamentoRendaFixaEntityMapper {

    @Mapping(target = "carteira", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    LancamentoRendaFixaEntity toLancamentoRendaFixaEntity(LancamentoRendaFixaDomain domain);

    @Mapping(target = "carteiraDomain", ignore = true)
    @Mapping(target = "ativoDomain", ignore = true)
    LancamentoRendaFixaDomain toLancamentoRendaFixaDomain(LancamentoRendaFixaEntity entity);
}
