package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.AtivoRequestDto;
import com.tracker.deepValueDomain.gen.model.AtivoResponseDto;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.AtivoDtoMappers;

public class AtivoPresenters {

    public static AtivoDomain toAtivoDomain(AtivoRequestDto ativoRequestDto) {
        return AtivoDtoMappers.INSTANCE.toTicketDomain(ativoRequestDto);
    }

    public static AtivoResponseDto toAtivoResponseDto(AtivoDomain ativoDomain) {
        return AtivoDtoMappers.INSTANCE.toTicketResponseDto(ativoDomain);
    }
}
