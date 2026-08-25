package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.HistoricoPrecoResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface HistoricoPrecoDtoMappers {

    HistoricoPrecoDtoMappers INSTANCE = Mappers.getMapper(HistoricoPrecoDtoMappers.class);

    HistoricoPrecoResponseDto toHistoricoPrecoResponseDto(HistoricoPrecoDomain domain);

    List<HistoricoPrecoResponseDto> toListHistoricoPrecoResponseDto(List<HistoricoPrecoDomain> domains);
}
