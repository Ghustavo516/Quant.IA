package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.LancamentoDomain;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LancamentoEntityMapper {

    LancamentoEntity toLancamentoEntity(LancamentoDomain domain);

    LancamentoDomain toLancamentoDomain(LancamentoEntity entity);
}
