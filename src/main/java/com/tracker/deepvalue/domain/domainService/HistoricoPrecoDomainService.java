package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;

public interface HistoricoPrecoDomainService {

    HistoricoPrecoDomain consultaPorId(Long idHistorico);

    HistoricoPrecoDomain cadastraHistorico(HistoricoPrecoDomain domain);

    void deletaHistorico(Long idHistorico);
}
