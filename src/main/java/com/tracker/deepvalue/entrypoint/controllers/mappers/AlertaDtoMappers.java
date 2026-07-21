package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.AlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.AlertaResponseDto;
import com.tracker.deepValueDomain.gen.model.AlertaResumoResponseDto;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AlertaDtoMappers {

//    AlertaDtoMappers INSTANCE = Mappers.getMapper(AlertaDtoMappers.class);
//
//    @Mapping(target = "id", ignore = true)
//    AlertaDomain toAlertaDomain(AlertaRequestDto alertaRequestDto);
//
//    AlertaResponseDto toAlertaResponseDto(AlertaDomain alertaDomain);
//
//    AlertaResumoResponseDto toAlertaResumoResponseDto(AlertaDomain alertaDomain);
//
//    List<AlertaResponseDto> toListAlertaResponseDto(List<AlertaDomain> alertaDomainList);

}
