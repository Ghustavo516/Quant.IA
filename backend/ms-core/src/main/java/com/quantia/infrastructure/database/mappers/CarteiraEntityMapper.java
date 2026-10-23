package com.quantia.infrastructure.database.mappers;

import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.database.entities.CarteiraEntity;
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

    default CarteiraEntity toCarteiraEntityWithRelationships(CarteiraDomain domain) {
        CarteiraEntity entity = toCarteiraEntity(domain);
        if (entity != null && entity.getAtivos() != null) {
            entity.getAtivos().forEach(ativo -> ativo.setCarteira(entity));
        }
        return entity;
    }

    CarteiraDomain toCarteiraDomain(CarteiraEntity entity);

    List<CarteiraDomain> listToCarteiraDomain(List<CarteiraEntity> carteiraEntityList);
}
