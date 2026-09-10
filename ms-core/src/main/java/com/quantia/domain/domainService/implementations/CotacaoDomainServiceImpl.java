package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.CotacaoGateway;
import com.quantia.domain.domainService.CotacaoDomainService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CotacaoDomain;

import java.util.List;

public class CotacaoDomainServiceImpl implements CotacaoDomainService {

    private final CotacaoGateway gateway;

    public CotacaoDomainServiceImpl(CotacaoGateway cotacaoGateway) {
        this.gateway = cotacaoGateway;
    }

    @Override
    public CotacaoDomain getId(Long id) {
        return gateway.getId(id).orElseThrow(() -> new ResourceNotFoundException("Cotacão não encontrada"));
    }

    @Override
    public List<CotacaoDomain> getAll() {
        return gateway.getAll();
    }

    @Override
    public CotacaoDomain save(CotacaoDomain domain) {
        return gateway.saveOrUpdate(domain);
    }

    @Override
    public void delete(CotacaoDomain domain) {
        gateway.delete(domain);
    }
}
