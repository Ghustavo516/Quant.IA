package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.*;
import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.AlertaDtoMappers;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AlertaPresenters {

    private final AlertaDtoMappers mappers;

    public AlertaPresenters(AlertaDtoMappers mappers) {
        this.mappers = mappers;
    }

    public AlertaDomain toAlertaDomain(AlertaRequestDto alertaRequestDto) {
        return mappers.toAlertaDomain(alertaRequestDto);
    }

    public AlertaResponseDto toAlertaResponseDto(AlertaDomain alertaDomain) {
        return mappers.toAlertaResponseDto(alertaDomain);
    }

    public AlertaResumoResponseDto toAlertaResumoResponseDto(AlertaDomain alertaDomain) {
        return mappers.toAlertaResumoResponseDto(alertaDomain);
    }

    public List<AlertaResponseDto> toListAlertaResponseDto(List<AlertaDomain> alertaDomainList) {
        return mappers.toListAlertaResponseDto(alertaDomainList);
    }

    public StatusAlertaEnum toStatusAlertaEnum(StatusAlertaEnumDto statusAlertaEnumDto) {
        return mappers.toStatusAlertaEnum(statusAlertaEnumDto);
    }

    public TipoCondicaoAlertaEnum toCondicaoEnum(CondicaoEnumDto condicaoEnumDto) {
        return mappers.toCondicaoEnum(condicaoEnumDto);
    }
}
