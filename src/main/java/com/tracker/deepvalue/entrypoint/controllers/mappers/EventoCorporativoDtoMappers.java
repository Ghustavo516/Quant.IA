package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.EventoCorporativoRequestDto;
import com.tracker.deepValueDomain.gen.model.EventoCorporativoResponseDto;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EventoCorporativoDtoMappers {

    EventoCorporativoDtoMappers INSTANCE = Mappers.getMapper(EventoCorporativoDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativoVariavelDomain", ignore = true)
    EventoCorporativoDomain toEventoCorporativoDomain(EventoCorporativoRequestDto request);

    @Mapping(target = "idAtivo", source = "ativoVariavelDomain.id")
    EventoCorporativoResponseDto toEventoCorporativoResponseDto(EventoCorporativoDomain domain);
}
