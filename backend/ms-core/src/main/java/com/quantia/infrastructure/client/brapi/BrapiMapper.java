package com.quantia.infrastructure.client.brapi;

import com.quantia.domain.model.BrapiAtivoDomain;
import com.quantia.domain.model.BrapiDomain;
import com.quantia.infrastructure.client.brapi.dto.BrapiAtivoDto;
import com.quantia.infrastructure.client.brapi.dto.BrapiResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface BrapiMapper {

    BrapiDomain toDomain(BrapiResponseDto response);

    BrapiAtivoDomain toDomain(BrapiAtivoDto ativo);
}
