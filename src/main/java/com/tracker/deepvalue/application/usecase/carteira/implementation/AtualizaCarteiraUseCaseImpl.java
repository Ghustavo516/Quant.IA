package com.tracker.deepvalue.application.usecase.carteira.implementation;

import com.tracker.deepvalue.application.usecase.carteira.AtualizaCarteiraUseCase;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;

public class AtualizaCarteiraUseCaseImpl implements AtualizaCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public AtualizaCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public void atualizaCarteira(Long idCarteira) {

    }
}
