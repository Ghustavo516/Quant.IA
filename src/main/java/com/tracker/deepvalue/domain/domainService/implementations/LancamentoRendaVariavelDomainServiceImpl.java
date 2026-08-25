package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.LancamentoRendaVariavelGateway;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaVariavelDomainService;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public class LancamentoRendaVariavelDomainServiceImpl implements LancamentoRendaVariavelDomainService {

    private final LancamentoRendaVariavelGateway lancamentoRendaVariavelGateway;

    public LancamentoRendaVariavelDomainServiceImpl(LancamentoRendaVariavelGateway lancamentoRendaVariavelGateway) {
        this.lancamentoRendaVariavelGateway = lancamentoRendaVariavelGateway;
    }

    @Override
    public LancamentoVariavelDomain saveOrUpdate(LancamentoVariavelDomain domain) {
        return null;
    }
}
