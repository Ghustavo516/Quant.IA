package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.CotacaoDomain;

import java.util.Optional;

public interface CotacaoGateway {

    Optional<CotacaoDomain> getId(Long id);

    CotacaoDomain saveOrUpdate(CotacaoDomain domain);

    void delete(CotacaoDomain domain);
}
