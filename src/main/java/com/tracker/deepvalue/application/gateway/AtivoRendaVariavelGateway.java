package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;

public interface AtivoRendaVariavelGateway {

    AtivoVariavelDomain saveOrUpdate(AtivoVariavelDomain domain);
}
