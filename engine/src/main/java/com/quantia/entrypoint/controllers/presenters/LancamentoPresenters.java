package com.quantia.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.LancamentoRequestDto;
import com.tracker.deepValueDomain.gen.model.LancamentoResponseDto;
import com.quantia.domain.model.LancamentoDomain;
import com.quantia.entrypoint.controllers.mappers.LancamentoDtoMappers;

public class LancamentoPresenters {

    public static LancamentoDomain toLancamentoDomain(LancamentoRequestDto lancamentoRequestDto){
        return switch (lancamentoRequestDto.getCategoriaEnum()){
            case RENDA_FIXA -> LancamentoDtoMappers.INSTANCE.toLancamentoRendaFixaDomain(lancamentoRequestDto);
            case VARIAVEL -> LancamentoDtoMappers.INSTANCE.toLancamentoRendaVariavelDomain(lancamentoRequestDto);
        };
    }

    public static LancamentoResponseDto toLancamentoResponseDto(LancamentoDomain domain){
        return LancamentoDtoMappers.INSTANCE.toLancamentoResponseDto(domain);
    }
}
