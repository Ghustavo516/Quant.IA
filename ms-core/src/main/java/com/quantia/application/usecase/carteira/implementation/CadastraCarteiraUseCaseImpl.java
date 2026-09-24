package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.usecase.carteira.CadastraCarteiraUseCase;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.model.CarteiraDomain;

public class CadastraCarteiraUseCaseImpl implements CadastraCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public CadastraCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public CarteiraDomain cadastraCarteira(CarteiraDomain domain) {
        return carteiraDomainService.save(domain);
    }
}
