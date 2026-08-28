package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.LancamentoRequestDto;
import com.tracker.deepValueDomain.gen.model.LancamentoResponseDto;
import com.tracker.deepvalue.domain.model.LancamentoDomain;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LancamentoDtoMappers {

    LancamentoDtoMappers INSTANCE = Mappers.getMapper(LancamentoDtoMappers.class);

    LancamentoDomain toLancamentoDomain(LancamentoRequestDto request);

    LancamentoResponseDto  toLancamentoResponseDto(LancamentoDomain domain);
}
