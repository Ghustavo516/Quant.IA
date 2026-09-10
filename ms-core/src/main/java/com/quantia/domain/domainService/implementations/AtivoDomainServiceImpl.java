package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.AtivoGateway;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoDomain;

import java.util.List;

public class AtivoDomainServiceImpl implements AtivoDomainService {

    private final AtivoGateway gateway;

    public AtivoDomainServiceImpl(AtivoGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public AtivoDomain getId(Long id) {
        return gateway.getId(id).orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));
    }

    @Override
    public List<AtivoDomain> getAll() {
        return gateway.getAll();
    }

    @Override
    public void delete(AtivoDomain domain) {
        gateway.delete(domain);
    }
}
