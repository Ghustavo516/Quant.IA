package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.CarteiraGateway;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.exception.ResourceNotFoundException;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.List;

public class CarteiraDomainServiceImpl implements CarteiraDomainService {

    private final CarteiraGateway gateway;

    public CarteiraDomainServiceImpl(CarteiraGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public CarteiraDomain getId(Long id) {
        return gateway.getId(id).orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada"));
    }

    @Override
    public List<CarteiraDomain> getAll() {
        return gateway.getAll();
    }

    @Override
    public CarteiraDomain save(CarteiraDomain domain) {
        return gateway.save(domain);
    }

    @Override
    public void delete(CarteiraDomain domain) {
        gateway.delete(domain);
    }
}
