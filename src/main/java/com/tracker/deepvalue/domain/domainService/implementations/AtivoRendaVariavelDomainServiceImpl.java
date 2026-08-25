package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.AtivoRendaVariavelGateway;
import com.tracker.deepvalue.domain.domainService.AtivoRendaVariavelDomainService;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;

public class AtivoRendaVariavelDomainServiceImpl implements AtivoRendaVariavelDomainService {

    private final AtivoRendaVariavelGateway gateway;

    public AtivoRendaVariavelDomainServiceImpl(AtivoRendaVariavelGateway ativoRendaVariavelGateway) {
        this.gateway = ativoRendaVariavelGateway;
    }

    @Override
    public AtivoVariavelDomain saveOrUpdate(AtivoVariavelDomain domain) {
        return gateway.saveOrUpdate(domain);
    }
}
