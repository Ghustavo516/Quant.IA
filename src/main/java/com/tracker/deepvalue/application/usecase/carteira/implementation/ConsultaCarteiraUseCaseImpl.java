package com.tracker.deepvalue.application.usecase.carteira.implementation;

import com.tracker.deepvalue.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.Optional;

public class ConsultaCarteiraUseCaseImpl implements ConsultaCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;

    public ConsultaCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService) {
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public CarteiraDomain consultaCarteiraPorId(Long id) {
        return carteiraDomainService.consultaPorId(id);
    }
}
