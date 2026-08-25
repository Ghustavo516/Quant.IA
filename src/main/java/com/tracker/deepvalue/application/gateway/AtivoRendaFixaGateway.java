package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;

public interface AtivoRendaFixaGateway {

    AtivoRendaFixaDomain saveOrUpdate(AtivoRendaFixaDomain domain);
}
