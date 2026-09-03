package com.quantia.infrastructure.database.mappers;

import com.quantia.domain.model.LancamentoVariavelDomain;
import com.quantia.infrastructure.database.entities.LancamentoVariavelEntity;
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
