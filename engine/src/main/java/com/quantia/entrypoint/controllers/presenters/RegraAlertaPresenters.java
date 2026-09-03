package com.quantia.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.RegraAlertaRequestDto;
import com.tracker.deepValueDomain.gen.model.RegraAlertaResponseDto;
import com.quantia.domain.model.RegraAlertaDomain;
import com.quantia.entrypoint.controllers.mappers.RegraAlertaDtoMappers;

public class RegraAlertaPresenters {

    public static RegraAlertaDomain toRegraAlertaDomain(RegraAlertaRequestDto regraAlertaRequestDto){
        return RegraAlertaDtoMappers.INSTANCE.toRegraAlertaDomain(regraAlertaRequestDto);
    }

    public static RegraAlertaResponseDto regraAlertaResponseDto(RegraAlertaDomain domain){
        return RegraAlertaDtoMappers.INSTANCE.toRegraAlertaResponseDto(domain);
    }
}
