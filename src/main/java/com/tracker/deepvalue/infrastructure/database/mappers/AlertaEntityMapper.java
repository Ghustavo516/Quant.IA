package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AlertaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = {AtivoEntityMapper.class, CarteiraEntityMapper.class, RegraAlertaEntityMapper.class}
)
public interface AlertaEntityMapper {

    @Mapping(target = "ativo", source = "ativoDomain")
    @Mapping(target = "regraAlerta", source = "regraAlertaDomain")
    AlertaEntity toAlertaEntity(AlertaDomain domain);

    @Mapping(target = "ativoDomain", source = "ativo")
    @Mapping(target = "regraAlertaDomain", source = "regraAlerta")
    AlertaDomain toAlertaDomain(AlertaEntity entity);

    List<AlertaDomain> toAlertaDomainList(List<AlertaEntity> alertaEntities);
}
