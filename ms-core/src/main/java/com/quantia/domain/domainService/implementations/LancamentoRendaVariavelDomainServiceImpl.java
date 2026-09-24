package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.LancamentoRendaVariavelGateway;
import com.quantia.domain.domainService.LancamentoRendaVariavelDomainService;
import com.quantia.domain.model.LancamentoVariavelDomain;

public class LancamentoRendaVariavelDomainServiceImpl implements LancamentoRendaVariavelDomainService {

    private final LancamentoRendaVariavelGateway gateway;

    public LancamentoRendaVariavelDomainServiceImpl(LancamentoRendaVariavelGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public LancamentoVariavelDomain saveOrUpdate(LancamentoVariavelDomain domain) {
        return gateway.saveOrUpdateLancamentoRendaVariavel(domain);
    }
}
