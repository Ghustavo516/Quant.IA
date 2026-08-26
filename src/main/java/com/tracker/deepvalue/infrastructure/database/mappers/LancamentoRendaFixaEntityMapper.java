package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoRendaFixaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LancamentoRendaFixaEntityMapper {

    LancamentoRendaFixaEntity toLancamentoRendaFixaEntity(LancamentoRendaFixaDomain domain);

    LancamentoRendaFixaDomain toLancamentoRendaFixaDomain(LancamentoRendaFixaEntity entity);
}
