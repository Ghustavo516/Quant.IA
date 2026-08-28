package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.LancamentoRequestDto;
import com.tracker.deepValueDomain.gen.model.LancamentoResponseDto;
import com.tracker.deepvalue.domain.model.LancamentoDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.LancamentoDtoMappers;

public class LancamentoPresenters {

    public static LancamentoDomain toLancamentoDomain(LancamentoRequestDto lancamentoRequestDto){
        return LancamentoDtoMappers.INSTANCE.toLancamentoDomain(lancamentoRequestDto);
    }

    public static LancamentoResponseDto toLancamentoResponseDto(LancamentoDomain domain){
        return LancamentoDtoMappers.INSTANCE.toLancamentoResponseDto(domain);
    }
}
