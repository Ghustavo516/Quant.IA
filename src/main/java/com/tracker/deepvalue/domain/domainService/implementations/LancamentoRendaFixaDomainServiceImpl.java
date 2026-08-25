package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.LancamentoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaFixaDomainService;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;

public class LancamentoRendaFixaDomainServiceImpl implements LancamentoRendaFixaDomainService {

    private final LancamentoRendaFixaGateway gateway;

    public LancamentoRendaFixaDomainServiceImpl(LancamentoRendaFixaGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public LancamentoRendaFixaDomain saveOrUpdate(LancamentoRendaFixaDomain domain) {
        return gateway.saveOrUpdate(domain);
    }
}
