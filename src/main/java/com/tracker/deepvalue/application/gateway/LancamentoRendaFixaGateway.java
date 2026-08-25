package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;

public interface LancamentoRendaFixaGateway {

    LancamentoRendaFixaDomain saveOrUpdate(LancamentoRendaFixaDomain domain);
}
