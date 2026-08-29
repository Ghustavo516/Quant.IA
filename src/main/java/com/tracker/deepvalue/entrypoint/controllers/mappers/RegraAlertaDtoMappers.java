package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.RegraAlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.RegraAlertaResponseDto;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RegraAlertaDtoMappers {

    RegraAlertaDtoMappers INSTANCE = Mappers.getMapper(RegraAlertaDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    RegraAlertaDomain toRegraAlertaDomain(RegraAlertaRequestDto request);

    RegraAlertaResponseDto toRegraAlertaResponseDto(RegraAlertaDomain domain);
}
