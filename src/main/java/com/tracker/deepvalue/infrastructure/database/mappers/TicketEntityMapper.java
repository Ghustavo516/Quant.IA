package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TicketEntityMapper {

    AtivoEntity toTicketEntity(AtivoDomain domain);

    AtivoDomain toTicketDomain(AtivoEntity entity);

    List<AtivoDomain> listToTicketDomain(List<AtivoEntity> entities);
}
