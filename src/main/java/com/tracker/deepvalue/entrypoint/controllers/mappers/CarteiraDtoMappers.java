package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CarteiraDtoMappers {

    CarteiraDtoMappers INSTANCE = Mappers.getMapper(CarteiraDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    CarteiraDomain toCarteiraDomain(CarteiraRequestDto carteiraRequestDto);

    //todo: alterar isso porque ainda não fiz o mapeamento de alerta, pois isso ignorado
    @Mapping(target = "alertas", ignore = true)
    CarteiraResponseDto toCarteiraResponseDto(CarteiraDomain domain);

    List<CarteiraResponseDto> toListCarteiraResponseDto(List<CarteiraDomain> carteiraDomainList);

}
