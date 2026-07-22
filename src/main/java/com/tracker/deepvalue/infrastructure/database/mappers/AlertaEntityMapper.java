package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AlertaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AlertaEntityMapper {

    AlertaEntityMapper INSTANCE = Mappers.getMapper(AlertaEntityMapper.class);

    @Mapping(target = "ticket", source = "ticketDomain")
    @Mapping(target = "carteira", source = "carteiraDomain")
    AlertaEntity toAlertaEntity(AlertaDomain domain);

    @Mapping(target = "ticketDomain", source = "ticket")
    @Mapping(target = "carteiraDomain", source = "carteira")
    AlertaDomain toAlertaDomain(AlertaEntity entity);

    @Mapping(target = "ticketDomain", source = "ticket")
    @Mapping(target = "carteiraDomain", source = "carteira")
    List<AlertaDomain> toAlertaDomainList(List<AlertaEntity> alertaEntities);
}
