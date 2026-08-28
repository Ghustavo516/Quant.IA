package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.CotacaoRequestDto;
import com.tracker.deepValueDomain.gen.model.CotacaoResponseDto;
import com.tracker.deepvalue.domain.model.CotacaoDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.CotacaoDtoMappers;

public class CotacaoPresenters {

    public static CotacaoDomain toCotacaoDomain(CotacaoRequestDto cotacaoRequestDto){
        return CotacaoDtoMappers.INSTANCE.toCotacaoDomain(cotacaoRequestDto);
    }

    public static CotacaoResponseDto toCotacaoResponseDto(CotacaoDomain cotacaoDomain){
        return CotacaoDtoMappers.INSTANCE.toCotacaoResponseDto(cotacaoDomain);
    }
}
