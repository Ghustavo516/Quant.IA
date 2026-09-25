package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.CarteiraDomain;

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
    public CarteiraDomain consultaCarteira(Long id) {
        CarteiraDomain carteira = carteiraDomainService.getId(id);
        List<AlertaDomain> alertas = alertaDomainService.consultaAllAlertas(id, null);
        //carteira.setAlertas(alertas);
        return carteira;
    }
}
