package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = AlertaDtoMappers.class)
public interface CarteiraDtoMappers {

    CarteiraDtoMappers INSTANCE = Mappers.getMapper(CarteiraDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "alertas", ignore = true)
    CarteiraDomain toCarteiraDomain(CarteiraRequestDto carteiraRequestDto);

    CarteiraResponseDto toCarteiraResponseDto(CarteiraDomain domain);

    List<CarteiraResponseDto> toListCarteiraResponseDto(List<CarteiraDomain> carteiraDomainList);
}
