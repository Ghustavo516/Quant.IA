package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public interface LancamentoRendaVariavelGateway {

    LancamentoVariavelDomain saveOrUpdate(LancamentoVariavelDomain domain);
}
