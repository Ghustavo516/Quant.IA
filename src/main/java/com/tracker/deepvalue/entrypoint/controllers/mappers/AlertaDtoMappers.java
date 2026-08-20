package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.*;
import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = TicketDtoMappers.class)
public interface AlertaDtoMappers {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ticketDomain", source = "idAtivo")
    @Mapping(target = "carteiraDomain", ignore = true)
    @Mapping(target = "statusAlertaEnum", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "condicaoEnum", source = "condicao")
    AlertaDomain toAlertaDomain(AlertaRequestDto alertaRequestDto);

    @Mapping(target = "idCarteira", source = "carteiraDomain.id")
    @Mapping(target = "ativo", source = "ticketDomain")
    @Mapping(target = "condicao", source = "condicaoEnum")
    @Mapping(target = "status", source = "statusAlertaEnum")
    AlertaResponseDto toAlertaResponseDto(AlertaDomain alertaDomain);

    @Mapping(target = "ativo", source = "ticketDomain.nome")
    @Mapping(target = "condicao", source = "condicaoEnum")
    @Mapping(target = "status", source = "statusAlertaEnum")
    AlertaResumoResponseDto toAlertaResumoResponseDto(AlertaDomain alertaDomain);

    TipoCondicaoAlertaEnum toCondicaoEnum(CondicaoEnumDto condicaoEnumDto);

    CondicaoEnumDto toCondicaoEnumDto(TipoCondicaoAlertaEnum tipoCondicaoAlertaEnum);

    StatusAlertaEnum toStatusAlertaEnum(StatusAlertaEnumDto statusAlertaEnumDto);

    StatusAlertaEnumDto toStatusAlertaEnumDto(StatusAlertaEnum statusAlertaEnum);

    List<AlertaResponseDto> toListAlertaResponseDto(List<AlertaDomain> alertaDomainList);

    default AtivoDomain mapIdAtivoToTicketDomain(Long idAtivo) {
        if (idAtivo == null) {
            return null;
        }
        AtivoDomain ativoDomain = new AtivoDomain();
        ativoDomain.setId(idAtivo);
        return ativoDomain;
    }

    default OffsetDateTime map(LocalDate value) {
        return value != null ? value.atStartOfDay().atOffset(ZoneOffset.UTC) : null;
    }

    default LocalDate map(OffsetDateTime value) {
        return value != null ? value.toLocalDate() : null;
    }
}
