package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.LancamentoGateway;
import com.tracker.deepvalue.domain.domainService.LancamentoDomainService;
import com.tracker.deepvalue.domain.exception.ResourceNotFoundException;
import com.tracker.deepvalue.domain.model.LancamentoDomain;

import java.util.List;

public class LancamentoDomainServiceImpl implements LancamentoDomainService {

    private final LancamentoGateway gateway;

    public LancamentoDomainServiceImpl(LancamentoGateway lancamentoGateway) {
        this.gateway = lancamentoGateway;
    }

    @Override
    public LancamentoDomain getId(Long id) {
        return gateway.getId(id).orElseThrow(() -> new ResourceNotFoundException("Lancamento não encontrado"));
    }

    @Override
    public List<LancamentoDomain> getAll() {
        return gateway.getAll();
    }

    @Override
    public void delete(LancamentoDomain domain) {
        gateway.delete(domain);
    }
}
