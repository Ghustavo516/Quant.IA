package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.usecase.carteira.EncerraCarteiraUseCase;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.model.CarteiraDomain;

public class EncerraCarteiraUseCaseImpl implements EncerraCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public EncerraCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public void encerraCarteira(Long idCarteira) {
        CarteiraDomain carteiraDomain = carteiraDomainService.getId(idCarteira);
        carteiraDomainService.delete(carteiraDomain);
    }
}
