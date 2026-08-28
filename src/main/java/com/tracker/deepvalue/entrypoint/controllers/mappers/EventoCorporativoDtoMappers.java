package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.EventoCorporativoRequestDto;
import com.tracker.deepValueDomain.gen.model.EventoCorporativoResponseDto;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EventoCorporativoDtoMappers {

    EventoCorporativoDtoMappers INSTANCE = Mappers.getMapper(EventoCorporativoDtoMappers.class);

    EventoCorporativoDomain toEventoCorporativoDomain(EventoCorporativoRequestDto request);

    EventoCorporativoResponseDto toEventoCorporativoResponseDto(EventoCorporativoDomain domain);
}
