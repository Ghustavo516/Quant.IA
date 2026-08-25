package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.LancamentoRendaVariavelGateway;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaVariavelDomainService;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public class LancamentoRendaVariavelDomainServiceImpl implements LancamentoRendaVariavelDomainService {

    private final LancamentoRendaVariavelGateway gateway;

    public LancamentoRendaVariavelDomainServiceImpl(LancamentoRendaVariavelGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public LancamentoVariavelDomain saveOrUpdate(LancamentoVariavelDomain domain) {
        return gateway.saveOrUpdate(domain);
    }
}
