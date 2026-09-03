package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.usecase.carteira.ConsultaAllCarteirasUseCase;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.model.CarteiraDomain;

import java.util.List;

public class ConsultaAllCarteirasUseCaseImpl implements ConsultaAllCarteirasUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public ConsultaAllCarteirasUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public List<CarteiraDomain> consultaAllCarteriras() {
        return carteiraDomainService.getAll();
    }
}
