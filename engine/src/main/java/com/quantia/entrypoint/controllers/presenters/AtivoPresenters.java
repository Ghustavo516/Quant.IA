package com.quantia.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.AtivoRequestDto;
import com.tracker.deepValueDomain.gen.model.AtivoResponseDto;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.entrypoint.controllers.mappers.AtivoDtoMappers;

public class AtivoPresenters {

    public static AtivoDomain toAtivoDomain(AtivoRequestDto ativoRequestDto) {
        return switch (ativoRequestDto.getCategoriaEnum()){
            case RENDA_FIXA -> AtivoDtoMappers.INSTANCE.toAtivoRendaFixaDomain(ativoRequestDto);
            case VARIAVEL -> AtivoDtoMappers.INSTANCE.toAtivoRendaVariavelDomain(ativoRequestDto);
        };
    }

    public static AtivoResponseDto toAtivoResponseDto(AtivoDomain ativoDomain) {
        return AtivoDtoMappers.INSTANCE.toTicketResponseDto(ativoDomain);
    }
}
