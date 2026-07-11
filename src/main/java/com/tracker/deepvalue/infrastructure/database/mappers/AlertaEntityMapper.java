package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AlertaEntity;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

public interface AlertaEntityMapper {

    AlertaEntityMapper INSTANCE = Mappers.getMapper(AlertaEntityMapper.class);

    //todo: verificar a neccessidade de realizar o mapeamento customizado
    AlertaEntity toAlertaEntity(AlertaDomain domain);

    AlertaDomain toAlertaDomain(AlertaEntity entity);
}
