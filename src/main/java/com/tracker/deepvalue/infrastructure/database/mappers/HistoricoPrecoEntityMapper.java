package com.tracker.deepvalue.infrastructure.database.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface HistoricoPrecoEntityMapper {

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
