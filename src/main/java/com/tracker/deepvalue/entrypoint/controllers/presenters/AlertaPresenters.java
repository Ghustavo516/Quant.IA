package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.*;
import com.tracker.deepvalue.domain.enums.CondicaoEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.AlertaDtoMappers;

import java.util.List;

public class AlertaPresenters {

    public static AlertaDomain toAlertaDomain(AlertaRequestDto alertaRequestDto){
        return AlertaDtoMappers.INSTANCE.toAlertaDomain(alertaRequestDto);
    }

//    public static AlertaDomain toAlertaDomain(AtualizarStatusAlertaRequestDto alertaRequestDto){
//        return AlertaDtoMappers.INSTANCE.toAlertaDomain(alertaRequestDto);
//    }

    public static AlertaResponseDto toAlertaResponseDto(AlertaDomain alertaDomain){
        return AlertaDtoMappers.INSTANCE.toAlertaResponseDto(alertaDomain);
    }

    public static AlertaResumoResponseDto toAlertaResumoResponsseDto(AlertaDomain alertaDomain){
        return AlertaDtoMappers.INSTANCE.toAlertaResumoResponseDto(alertaDomain);
    }

    public static List<AlertaResponseDto> toListAlertaResponseDto(List<AlertaDomain> alertaDomainList){
        return AlertaDtoMappers.INSTANCE.toListAlertaResponseDto(alertaDomainList);
    }

    public static StatusAlertaEnum toStatusAlertaEnum(StatusAlertaEnumDto statusAlertaEnumDto){
        return AlertaDtoMappers.INSTANCE.toStatusAlertaEnum(statusAlertaEnumDto);
    }

    public static CondicaoEnum toCondicaoEnum(CondicaoEnumDto condicaoEnumDto){
        return AlertaDtoMappers.INSTANCE.toCondicaoEnum(condicaoEnumDto);
    }
}
