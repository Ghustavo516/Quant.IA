package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.*;
import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = AtivoDtoMappers.class)
public interface AlertaDtoMappers {

    AlertaDtoMappers INSTANCE = Mappers.getMapper(AlertaDtoMappers.class);

    AlertaDomain toAlertaDomain(AlertaRequestDto requestDto);

    AlertaResponseDto toAlertaResponseDto(AlertaDomain domain);
}
