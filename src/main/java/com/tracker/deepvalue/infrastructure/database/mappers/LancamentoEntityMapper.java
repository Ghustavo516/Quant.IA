package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.LancamentoDomain;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.domain.enums.CategoriaEnum;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoEntity;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoEntity;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoRendaFixaEntity;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoVariavelEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = {LancamentoRendaVariavelEntityMapper.class, LancamentoRendaFixaEntityMapper.class}
)
public interface LancamentoEntityMapper {

    default LancamentoEntity toLancamentoEntity(LancamentoDomain domain) {
        if (domain == null) {
            return null;
        }
        if (domain instanceof LancamentoVariavelDomain lancamentoVariavelDomain) {
            return toLancamentoVariavelEntity(lancamentoVariavelDomain);
        }
        if (domain instanceof LancamentoRendaFixaDomain lancamentoRendaFixaDomain) {
            return toLancamentoRendaFixaEntity(lancamentoRendaFixaDomain);
        }
        throw new IllegalArgumentException("Tipo de lancamento nao suportado: " + domain.getClass().getName());
    }

    default LancamentoDomain toLancamentoDomain(LancamentoEntity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof LancamentoVariavelEntity lancamentoVariavelEntity) {
            return toLancamentoVariavelDomain(lancamentoVariavelEntity);
        }
        if (entity instanceof LancamentoRendaFixaEntity lancamentoRendaFixaEntity) {
            return toLancamentoRendaFixaDomain(lancamentoRendaFixaEntity);
        }
        throw new IllegalArgumentException("Tipo de lancamento entity nao suportado: " + entity.getClass().getName());
    }

    @Mapping(target = "carteira", source = "carteiraDomain")
    @Mapping(target = "ativo", source = "ativoDomain")
    LancamentoVariavelEntity toLancamentoVariavelEntity(LancamentoVariavelDomain domain);

    @Mapping(target = "carteira", source = "carteiraDomain")
    @Mapping(target = "ativo", source = "ativoDomain")
    LancamentoRendaFixaEntity toLancamentoRendaFixaEntity(LancamentoRendaFixaDomain domain);

    @Mapping(target = "carteiraDomain", source = "carteira")
    @Mapping(target = "ativoDomain", source = "ativo")
    LancamentoVariavelDomain toLancamentoVariavelDomain(LancamentoVariavelEntity entity);

    @Mapping(target = "carteiraDomain", source = "carteira")
    @Mapping(target = "ativoDomain", source = "ativo")
    LancamentoRendaFixaDomain toLancamentoRendaFixaDomain(LancamentoRendaFixaEntity entity);

    default CarteiraEntity map(CarteiraDomain domain) {
        if (domain == null) {
            return null;
        }
        CarteiraEntity carteiraEntity = new CarteiraEntity();
        carteiraEntity.setId(domain.getId());
        return carteiraEntity;
    }

    default CarteiraDomain map(CarteiraEntity entity) {
        if (entity == null) {
            return null;
        }
        CarteiraDomain carteiraDomain = new CarteiraDomain();
        carteiraDomain.setId(entity.getId());
        return carteiraDomain;
    }

    default AtivoEntity map(AtivoDomain domain) {
        if (domain == null) {
            return null;
        }
        AtivoEntity ativoEntity = new AtivoEntity();
        ativoEntity.setId(domain.getId());
        ativoEntity.setCategoriaEnum(domain.getCategoriaEnum());
        return ativoEntity;
    }

    default AtivoDomain map(AtivoEntity entity) {
        if (entity == null) {
            return null;
        }
        CategoriaEnum categoria = entity.getCategoriaEnum();
        if (CategoriaEnum.VARIAVEL.equals(categoria)) {
            AtivoVariavelDomain domain = new AtivoVariavelDomain();
            domain.setId(entity.getId());
            domain.setCategoriaEnum(categoria);
            return domain;
        }
        if (CategoriaEnum.RENDA_FIXA.equals(categoria)) {
            AtivoRendaFixaDomain domain = new AtivoRendaFixaDomain();
            domain.setId(entity.getId());
            domain.setCategoriaEnum(categoria);
            return domain;
        }
        return null;
    }
}
