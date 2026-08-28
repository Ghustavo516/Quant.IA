package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoRendaFixaEntity;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = {LancamentoRendaFixaEntityMapper.class, AlertaEntityMapper.class}
)
public interface AtivoRendaFixaEntityMapper {

    @Mapping(target = "carteira", source = "carteiraDomain")
    AtivoRendaFixaEntity toAtivoRendaFixaEntity(AtivoRendaFixaDomain domain);

    @Mapping(target = "carteiraDomain", source = "carteira")
    AtivoRendaFixaDomain toAtivoRendaFixaDomain(AtivoRendaFixaEntity entity);

    default CarteiraEntity map(CarteiraDomain domain) {
        if (domain == null) {
            return null;
        }
        CarteiraEntity entity = new CarteiraEntity();
        entity.setId(domain.getId());
        return entity;
    }

    default CarteiraDomain map(CarteiraEntity entity) {
        if (entity == null) {
            return null;
        }
        CarteiraDomain domain = new CarteiraDomain();
        domain.setId(entity.getId());
        return domain;
    }
}
