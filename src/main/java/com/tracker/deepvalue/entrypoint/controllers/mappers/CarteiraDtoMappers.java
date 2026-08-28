package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = AlertaDtoMappers.class)
public interface CarteiraDtoMappers {

    CarteiraDtoMappers INSTANCE = Mappers.getMapper(CarteiraDtoMappers.class);

    CarteiraDomain toCarteiraDomain(CarteiraRequestDto request);

    CarteiraResponseDto toCarteiraResponseDto(CarteiraDomain domain);
}
