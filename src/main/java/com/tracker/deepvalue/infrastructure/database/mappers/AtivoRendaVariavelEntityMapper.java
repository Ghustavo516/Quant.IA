package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoVariavelEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = {CotacaoEntityMapper.class, EventoCorporativoEntityMapper.class, LancamentoRendaVariavelEntityMapper.class}
)
public interface AtivoRendaVariavelEntityMapper {

    @Mapping(target = "carteira", source = "carteiraDomain")
    AtivoVariavelEntity toAtivoRendaVariavelEntity(AtivoVariavelDomain domain);

    @Mapping(target = "carteiraDomain", source = "carteira")
    AtivoVariavelDomain toAtivoRendaVariavelDomain(AtivoVariavelEntity entity);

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
