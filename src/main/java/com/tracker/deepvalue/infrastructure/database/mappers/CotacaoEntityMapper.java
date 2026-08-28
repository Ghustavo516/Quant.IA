package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.CotacaoDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.entities.CotacaoEntity;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoVariavelEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CotacaoEntityMapper {

    @Mapping(target = "ativoVariavel", source = "ativoVariavelDomain")
    @Mapping(target = "tipoEventoEnum", ignore = true)
    CotacaoEntity toCotacaoEntity(CotacaoDomain domain);

    @Mapping(target = "ativoVariavelDomain", source = "ativoVariavel")
    CotacaoDomain toCotacaoDomain(CotacaoEntity entity);

    default AtivoVariavelEntity map(AtivoVariavelDomain domain) {
        if (domain == null) {
            return null;
        }
        AtivoVariavelEntity entity = new AtivoVariavelEntity();
        entity.setId(domain.getId());
        return entity;
    }

    default AtivoVariavelDomain map(AtivoVariavelEntity entity) {
        if (entity == null) {
            return null;
        }
        AtivoVariavelDomain domain = new AtivoVariavelDomain();
        domain.setId(entity.getId());
        return domain;
    }
}
