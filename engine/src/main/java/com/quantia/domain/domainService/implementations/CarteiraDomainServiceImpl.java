package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.CarteiraGateway;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CarteiraDomain;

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
