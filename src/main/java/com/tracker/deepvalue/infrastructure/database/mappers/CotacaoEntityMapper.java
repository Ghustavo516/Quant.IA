package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.CotacaoDomain;
import com.tracker.deepvalue.infrastructure.database.entities.CotacaoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CotacaoEntityMapper {

    CotacaoEntity toCotacaoEntity(CotacaoDomain domain);

    CotacaoDomain toCotacaoDomain(CotacaoEntity entity);
}
