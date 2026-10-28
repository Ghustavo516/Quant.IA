package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.gateway.CurrentUserGateway;
import com.quantia.application.usecase.carteira.CadastraCarteiraUseCase;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.exception.ForbiddenException;
import com.quantia.domain.model.CarteiraDomain;

public class CadastraCarteiraUseCaseImpl implements CadastraCarteiraUseCase {

    private final CarteiraDomainService carteiraDomainService;
    private final CurrentUserGateway currentUserGateway;

    public CadastraCarteiraUseCaseImpl(CarteiraDomainService carteiraDomainService,
                                       CurrentUserGateway currentUserGateway) {
        this.carteiraDomainService = carteiraDomainService;
        this.currentUserGateway = currentUserGateway;
    }

    @Override
    public CarteiraDomain cadastraCarteira(CarteiraDomain domain) {
//        Long idUsuario = currentUserGateway.getCurrentUserId();
//        if (idUsuario == null) {
//            throw new ForbiddenException("Token sem identificação de usuário");
//        }
//        domain.setIdUsuario(idUsuario);
        return carteiraDomainService.save(domain);
    }
}
