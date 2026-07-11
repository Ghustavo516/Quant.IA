package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import org.mapstruct.factory.Mappers;

public interface CarteiraEntityMapper {

    CarteiraEntityMapper INSTANCE = Mappers.getMapper(CarteiraEntityMapper.class);

    CarteiraEntity toCarteiraEntity(CarteiraDomain domain);

    CarteiraDomain toCarteiraDomain(CarteiraEntity entity);
}
