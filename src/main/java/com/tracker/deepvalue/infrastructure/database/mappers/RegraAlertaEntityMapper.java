package com.tracker.deepvalue.infrastructure.database.mappers;

import com.tracker.deepvalue.domain.model.RegraAlertaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.RegraAlertaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RegraAlertaEntityMapper {

    @Mapping(target = "alerta", ignore = true)
    @Mapping(target = "parametros", source = "valorAlvo")
    RegraAlertaEntity toRegraAlertaEntity(RegraAlertaDomain domain);

    @Mapping(target = "valorAlvo", source = "parametros")
    RegraAlertaDomain toRegraAlertaDomain(RegraAlertaEntity entity);

    default String map(BigDecimal valor) {
        return valor == null ? null : valor.toPlainString();
    }

    default BigDecimal map(String valor) {
        return (valor == null || valor.isBlank()) ? null : new BigDecimal(valor);
    }
}
