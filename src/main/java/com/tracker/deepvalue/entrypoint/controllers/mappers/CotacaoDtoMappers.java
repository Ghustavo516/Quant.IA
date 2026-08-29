package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.CotacaoRequestDto;
import com.tracker.deepValueDomain.gen.model.CotacaoResponseDto;
import com.tracker.deepvalue.domain.model.CotacaoDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CotacaoDtoMappers {

    CotacaoDtoMappers INSTANCE = Mappers.getMapper(CotacaoDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativoVariavelDomain", ignore = true)
    CotacaoDomain toCotacaoDomain(CotacaoRequestDto request);

    @Mapping(target = "idAtivo", source = "ativoVariavelDomain.id")
    CotacaoResponseDto toCotacaoResponseDto(CotacaoDomain domain);
}
