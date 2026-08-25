package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.HistoricoPrecoResponseDto;
import com.tracker.deepvalue.entrypoint.controllers.mappers.HistoricoPrecoDtoMappers;

import java.util.List;

public class HistoricoPrecoPresenters {

    public static HistoricoPrecoResponseDto toHistoricoPrecoResponseDto(HistoricoPrecoDomain domain) {
        return HistoricoPrecoDtoMappers.INSTANCE.toHistoricoPrecoResponseDto(domain);
    }

    public static List<HistoricoPrecoResponseDto> toListHistoricoPrecoResponseDto(List<HistoricoPrecoDomain> domains) {
        return HistoricoPrecoDtoMappers.INSTANCE.toListHistoricoPrecoResponseDto(domains);
    }
}
