package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.AtivoRendaVariavelGateway;
import com.quantia.domain.domainService.AtivoRendaVariavelDomainService;
import com.quantia.domain.model.AtivoVariavelDomain;

public class AtivoRendaVariavelDomainServiceImpl implements AtivoRendaVariavelDomainService {

    private final AtivoRendaVariavelGateway gateway;

    public AtivoRendaVariavelDomainServiceImpl(AtivoRendaVariavelGateway ativoRendaVariavelGateway) {
        this.gateway = ativoRendaVariavelGateway;
    }

    @Override
    public AtivoVariavelDomain saveOrUpdate(AtivoVariavelDomain domain) {
        return gateway.saveOrUpdateAtivoRendaVariavel(domain);
    }
}
