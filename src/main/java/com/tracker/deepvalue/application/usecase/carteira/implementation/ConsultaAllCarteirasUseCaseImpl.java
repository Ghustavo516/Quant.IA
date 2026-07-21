package com.tracker.deepvalue.application.usecase.carteira.implementation;

import com.tracker.deepvalue.application.usecase.carteira.ConsultaAllCarteirasUseCase;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.List;

public class ConsultaAllCarteirasUseCaseImpl implements ConsultaAllCarteirasUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public ConsultaAllCarteirasUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public List<CarteiraDomain> consultaAllCarteriras() {
        return carteiraDomainService.consultaAllCarteira();
    }
}
