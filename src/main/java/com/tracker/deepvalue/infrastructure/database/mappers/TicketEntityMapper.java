package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.TicketDomain;
import com.tracker.deepvalue.infrastructure.database.entities.TicketEntity;
import org.mapstruct.factory.Mappers;

import java.util.List;

public interface TicketEntityMapper {

    TicketEntityMapper INSTANCE = Mappers.getMapper(TicketEntityMapper.class);

    TicketEntity toTicketEntity(TicketDomain domain);

    TicketDomain toTicketDomain(TicketEntity entity);

    List<TicketDomain> listToTicketDomain(List<TicketEntity> entities);
}
