package com.tracker.deepvalue.application.usecase.carteira.implementation;

import com.tracker.deepvalue.application.usecase.carteira.CadastraCarteiraUseCase;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

public class CadastraCarteiraUseCaseImpl implements CadastraCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public CadastraCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public void cadastraCarteira(CarteiraDomain domain) {
        carteiraDomainService.cadastraCarteria(domain);
    }
}
