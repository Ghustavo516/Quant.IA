package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = AtivoEntityMapper.class
)
public interface CarteiraEntityMapper {

    CarteiraEntity toCarteiraEntity(CarteiraDomain domain);

    CarteiraDomain toCarteiraDomain(CarteiraEntity entity);

    List<CarteiraDomain> listToCarteiraDomain(List<CarteiraEntity> carteiraEntityList);
}
