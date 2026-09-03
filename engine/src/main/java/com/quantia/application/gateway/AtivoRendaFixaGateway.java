package com.quantia.application.gateway;

import com.quantia.domain.model.AtivoRendaFixaDomain;

public interface AtivoRendaFixaGateway {

    AtivoRendaFixaDomain saveOrUpdate(AtivoRendaFixaDomain domain);
}
