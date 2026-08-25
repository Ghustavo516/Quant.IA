package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.domain.domainService.LancamentoRendaFixaDomainService;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;

public class LancamentoRendaFixaDomainServiceImpl implements LancamentoRendaFixaDomainService {

    private final LancamentoRendaFixaDomainService lancamentoRendaFixaDomainService;

    public LancamentoRendaFixaDomainServiceImpl(LancamentoRendaFixaDomainService lancamentoRendaFixaDomainService) {
        this.lancamentoRendaFixaDomainService = lancamentoRendaFixaDomainService;
    }

    @Override
    public LancamentoRendaFixaDomain saveOrUpdate(LancamentoRendaFixaDomain domain) {
        return null;
    }
}
