package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;
import com.tracker.deepvalue.infrastructure.database.entities.HistoricoPrecoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface HistoricoPrecoEntityMapper {

    HistoricoPrecoEntityMapper INSTANCE = Mappers.getMapper(HistoricoPrecoEntityMapper.class);

    @Mapping(source = "ticketDomain", target = "ticket")
    HistoricoPrecoEntity toHistoricoPrecoEntity(HistoricoPrecoDomain domain);

    @Mapping(source = "ticket", target = "ticketDomain")
    HistoricoPrecoDomain toHistoricoPrecoDomain(HistoricoPrecoEntity entity);

    default LocalDateTime map(OffsetDateTime value) {
        return value != null ? value.toLocalDateTime() : null;
    }

    default OffsetDateTime map(LocalDateTime value) {
        return value != null ? value.atOffset(ZoneOffset.UTC) : null;
    }
}
