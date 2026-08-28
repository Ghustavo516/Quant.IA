package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.AtivoRequestDto;
import com.tracker.deepValueDomain.gen.model.AtivoResponseDto;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AtivoDtoMappers {

    AtivoDtoMappers INSTANCE = Mappers.getMapper(AtivoDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "precoAtual", ignore = true)
    AtivoDomain toTicketDomain(AtivoRequestDto requestDto);

    AtivoResponseDto toTicketResponseDto(AtivoDomain ativoDomain);
}
