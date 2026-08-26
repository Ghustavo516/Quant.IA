package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.RegraAlertaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.RegraAlertaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RegraAlertaEntityMapper {

    RegraAlertaEntity toRegraAlertaEntity(RegraAlertaDomain domain);

    RegraAlertaDomain toRegraAlertaDomain(RegraAlertaEntity entity);
}
