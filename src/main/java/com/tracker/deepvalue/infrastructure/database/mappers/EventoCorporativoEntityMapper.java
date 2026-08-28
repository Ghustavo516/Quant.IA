package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoVariavelEntity;
import com.tracker.deepvalue.infrastructure.database.entities.EventoCorporativoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EventoCorporativoEntityMapper {

    @Mapping(target = "ativoVariavel", source = "ativoVariavelDomain")
    EventoCorporativoEntity toEventoCorporativoEntity(EventoCorporativoDomain domain);

    @Mapping(target = "ativoVariavelDomain", source = "ativoVariavel")
    EventoCorporativoDomain toEventoCorporativoDomain(EventoCorporativoEntity entity);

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
