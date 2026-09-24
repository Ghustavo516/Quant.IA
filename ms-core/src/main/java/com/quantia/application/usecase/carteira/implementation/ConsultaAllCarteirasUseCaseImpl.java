package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.gateway.CurrentUserGateway;
import com.quantia.application.usecase.carteira.ConsultaAllCarteirasUseCase;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.exception.ForbiddenException;
import com.quantia.domain.model.CarteiraDomain;

import java.util.List;

public class ConsultaAllCarteirasUseCaseImpl implements ConsultaAllCarteirasUseCase {

    private final CarteiraDomainService carteiraDomainService;
    private final CurrentUserGateway currentUserGateway;

    public ConsultaAllCarteirasUseCaseImpl(CarteiraDomainService carteiraDomainService,
                                           CurrentUserGateway currentUserGateway) {
        this.carteiraDomainService = carteiraDomainService;
        this.currentUserGateway = currentUserGateway;
    }

    @Override
    public List<CarteiraDomain> consultaAllCarteriras() {
        if (currentUserGateway.isCurrentUserAdmin()) {
            return carteiraDomainService.getAll();
        }
        Long idUsuario = currentUserGateway.getCurrentUserId();
        if (idUsuario == null) {
            throw new ForbiddenException("Token sem identificação de usuário");
        }
        return carteiraDomainService.getAllByUsuarioId(idUsuario);
    }
}
