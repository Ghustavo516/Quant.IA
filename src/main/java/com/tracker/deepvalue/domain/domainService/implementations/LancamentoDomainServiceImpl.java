package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.LancamentoGateway;
import com.tracker.deepvalue.domain.domainService.LancamentoDomainService;
import com.tracker.deepvalue.domain.model.LancamentoDomain;

public class LancamentoDomainServiceImpl implements LancamentoDomainService {

    private final LancamentoGateway lancamentoGateway;

    public LancamentoDomainServiceImpl(LancamentoGateway lancamentoGateway) {
        this.lancamentoGateway = lancamentoGateway;
    }

    @Override
    public LancamentoDomain getId(Long id) {
        return null;
    }

    @Override
    public void delete(LancamentoDomain domain) {

    }
}
