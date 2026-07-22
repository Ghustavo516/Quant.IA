package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.*;
import com.tracker.deepvalue.domain.enums.CondicaoEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AlertaDtoMappers {

    AlertaDtoMappers INSTANCE = Mappers.getMapper(AlertaDtoMappers.class);

    @Mapping(target = "id", source = "idAtivo")
    @Mapping(target = "statusAlertaEnum", ignore = true)
    AlertaDomain toAlertaDomain(AlertaRequestDto alertaRequestDto);

    AlertaResponseDto toAlertaResponseDto(AlertaDomain alertaDomain);

    AlertaResumoResponseDto toAlertaResumoResponseDto(AlertaDomain alertaDomain);

    CondicaoEnum toCondicaoEnum(CondicaoEnumDto condicaoEnumDto);

    CondicaoEnumDto toCondicaoEnumDto(CondicaoEnumDto condicaoEnumDto);

    StatusAlertaEnum toStatusAlertaEnum(StatusAlertaEnumDto statusAlertaEnumDto);

    StatusAlertaEnumDto toStatusAlertaEnumDto(StatusAlertaEnum statusAlertaEnum);

    List<AlertaResponseDto> toListAlertaResponseDto(List<AlertaDomain> alertaDomainList);
}
