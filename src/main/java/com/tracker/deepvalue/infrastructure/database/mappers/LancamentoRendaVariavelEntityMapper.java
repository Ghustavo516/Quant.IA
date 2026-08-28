package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoVariavelEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LancamentoRendaVariavelEntityMapper {

    @Mapping(target = "carteira", ignore = true)
    @Mapping(target = "ativo", ignore = true)
    LancamentoVariavelEntity toLancamentoVariavelEntity(LancamentoVariavelDomain domain);

    @Mapping(target = "carteiraDomain", ignore = true)
    @Mapping(target = "ativoDomain", ignore = true)
    LancamentoVariavelDomain toLancamentoVariavelDomain(LancamentoVariavelEntity entity);
}
