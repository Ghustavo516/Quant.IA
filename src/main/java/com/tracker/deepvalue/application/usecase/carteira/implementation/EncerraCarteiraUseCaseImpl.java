package com.tracker.deepvalue.application.usecase.carteira.implementation;

import com.tracker.deepvalue.application.usecase.carteira.EncerraCarteiraUseCase;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

public class EncerraCarteiraUseCaseImpl implements EncerraCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public EncerraCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public void encerraCarteira(Long idCarteira) {
        CarteiraDomain carteiraDomain = carteiraDomainService.consultaPorId(idCarteira);
        carteiraDomainService.encerraCarteira(carteiraDomain);
    }
}
