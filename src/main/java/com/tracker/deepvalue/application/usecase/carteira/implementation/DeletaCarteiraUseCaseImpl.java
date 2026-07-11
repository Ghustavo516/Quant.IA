package com.tracker.deepvalue.application.usecase.carteira.implementation;

import com.tracker.deepvalue.application.usecase.carteira.DeletaCarteiraUseCase;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;

public class DeletaCarteiraUseCaseImpl implements DeletaCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public DeletaCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public void deletaCarteira(Long id) {

    }
}
