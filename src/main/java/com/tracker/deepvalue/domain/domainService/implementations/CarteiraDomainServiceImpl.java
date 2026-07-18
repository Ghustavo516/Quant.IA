package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.CarteiraGateway;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

public class CarteiraDomainServiceImpl implements CarteiraDomainService {

    private final CarteiraGateway carteiraGateway;

    public CarteiraDomainServiceImpl(CarteiraGateway carteiraGateway) {
        this.carteiraGateway = carteiraGateway;
    }

    @Override
    public CarteiraDomain consultaPorId(Long idCarteira) {
        return null;
    }

    @Override
    public CarteiraDomain cadastraOuAtualizaCarteira(CarteiraDomain domain) {
        return null;
    }

    @Override
    public void deletaCarteira(Long idCarteira) {

    }
}
