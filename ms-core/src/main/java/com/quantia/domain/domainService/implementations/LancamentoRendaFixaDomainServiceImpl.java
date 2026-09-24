package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.LancamentoRendaFixaGateway;
import com.quantia.domain.domainService.LancamentoRendaFixaDomainService;
import com.quantia.domain.model.LancamentoRendaFixaDomain;

public class LancamentoRendaFixaDomainServiceImpl implements LancamentoRendaFixaDomainService {

    private final LancamentoRendaFixaGateway gateway;

    public LancamentoRendaFixaDomainServiceImpl(LancamentoRendaFixaGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public LancamentoRendaFixaDomain saveOrUpdate(LancamentoRendaFixaDomain domain) {
        return gateway.saveOrUpdateLancamentoRendaFixa(domain);
    }
}
