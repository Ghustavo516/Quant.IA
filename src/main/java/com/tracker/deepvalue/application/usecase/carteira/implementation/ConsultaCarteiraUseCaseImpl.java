package com.tracker.deepvalue.application.usecase.carteira.implementation;

import com.tracker.deepvalue.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.List;

public class ConsultaCarteiraUseCaseImpl implements ConsultaCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;
    private final AlertaDomainService alertaDomainService;

    public ConsultaCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService,
                                       AlertaDomainService alertaDomainService) {
        this.carteiraDomainService = carteiraDomainService;
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public CarteiraDomain consultaCarteiraPorId(Long id) {
        CarteiraDomain carteira = carteiraDomainService.consultaPorId(id);
        List<AlertaDomain> alertas = alertaDomainService.consultaAllAlertas(id, null);
        carteira.setAlertas(alertas);
        return carteira;
    }
}
