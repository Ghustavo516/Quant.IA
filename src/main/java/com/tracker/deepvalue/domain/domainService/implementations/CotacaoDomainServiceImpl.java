package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.CotacaoGateway;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import com.tracker.deepvalue.domain.model.CotacaoDomain;

public class CotacaoDomainServiceImpl implements CotacaoDomainService {

    private final CotacaoGateway cotacaoGateway;

    public CotacaoDomainServiceImpl(CotacaoGateway cotacaoGateway) {
        this.cotacaoGateway = cotacaoGateway;
    }

    @Override
    public CotacaoDomain getId(Long id) {
        return null;
    }

    @Override
    public CotacaoDomain save(CotacaoDomain domain) {
        return null;
    }

    @Override
    public void delete(CotacaoDomain domain) {

    }
}
