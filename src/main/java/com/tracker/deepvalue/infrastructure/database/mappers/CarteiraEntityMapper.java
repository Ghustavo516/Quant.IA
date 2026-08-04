package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CarteiraEntityMapper {

    CarteiraEntityMapper INSTANCE = Mappers.getMapper(CarteiraEntityMapper.class);

    CarteiraEntity toCarteiraEntity(CarteiraDomain domain);

    @Mapping(target = "alertas", ignore = true)
    CarteiraDomain toCarteiraDomain(CarteiraEntity entity);

    List<CarteiraDomain> listToCarteiraDomain(List<CarteiraEntity> carteiraEntityList);
}
