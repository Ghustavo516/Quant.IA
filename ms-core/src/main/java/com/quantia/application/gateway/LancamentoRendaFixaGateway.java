package com.quantia.application.gateway;

import com.quantia.domain.model.LancamentoRendaFixaDomain;

public interface LancamentoRendaFixaGateway {

    LancamentoRendaFixaDomain saveOrUpdate(LancamentoRendaFixaDomain domain);
}
