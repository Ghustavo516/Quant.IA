package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;
import com.tracker.deepvalue.infrastructure.database.entities.HistoricoPrecoEntity;
import org.mapstruct.factory.Mappers;

public interface HistoricoPrecoEntityMapper {

    HistoricoPrecoEntityMapper INSTANCE = Mappers.getMapper(HistoricoPrecoEntityMapper.class);

    HistoricoPrecoEntity toHistoricoPrecoEntity(HistoricoPrecoDomain domain);

    HistoricoPrecoDomain toHistoricoPrecoDomain(HistoricoPrecoEntity entity);
}
