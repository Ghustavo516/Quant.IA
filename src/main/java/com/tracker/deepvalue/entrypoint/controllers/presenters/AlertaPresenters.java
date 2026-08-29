package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.AlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.AlertaResponseDto;
import com.tracker.deepValueDomain.gen.model.StatusAlertaEnumDto;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.AlertaDtoMappers;
import org.springframework.stereotype.Component;

@Component
public class AlertaPresenters {

    public static AlertaDomain toAlertaDomain(AlertaRequestDto requestDto){
        return AlertaDtoMappers.INSTANCE.toAlertaDomain(requestDto);
    }

    public static AlertaResponseDto toAlertaResponseDto(AlertaDomain domain){
        return AlertaDtoMappers.INSTANCE.toAlertaResponseDto(domain);
    }

    public static StatusAlertaEnum toStatusAlertaEnum(StatusAlertaEnumDto statusAlertaEnumDto){
        return AlertaDtoMappers.INSTANCE.toStatusAlertaEnum(statusAlertaEnumDto);
    }
}
