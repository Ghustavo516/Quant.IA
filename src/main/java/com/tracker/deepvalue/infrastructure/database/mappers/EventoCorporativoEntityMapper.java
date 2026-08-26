package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;
import com.tracker.deepvalue.infrastructure.database.entities.EventoCorporativoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EventoCorporativoEntityMapper {

    EventoCorporativoEntity toEventoCorporativoEntity(EventoCorporativoDomain domain);

    EventoCorporativoDomain toEventoCorporativoDomain(EventoCorporativoEntity entity);
}
