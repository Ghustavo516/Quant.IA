package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoVariavelEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LancamentoRendaVariavelEntityMapper {

    LancamentoVariavelEntity toLancamentoVariavelEntity(LancamentoVariavelDomain domain);

    LancamentoVariavelDomain toLancamentoVariavelDomain(LancamentoVariavelEntity entity);
}
