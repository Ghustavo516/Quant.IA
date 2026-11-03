package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.gateway.CurrentUserGateway;
import com.quantia.application.usecase.carteira.ConsultaAllCarteirasUseCase;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.exception.ForbiddenException;
import com.quantia.domain.model.CarteiraDomain;
import org.hibernate.service.spi.ServiceException;

import java.rmi.ServerException;
import java.util.List;
import java.util.Optional;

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
        return carteiraDomainService.getAll();
    }

    @Override
    public List<CarteiraDomain> consultaAllCarteiraByUser(Long userId) {
        return carteiraDomainService.getAllByUsuarioId(userId);
    }

    @Override
    public List<CarteiraDomain> consultaAllCarteirasByTelegramUser(Long telegramUserId) {
        return carteiraDomainService.getAllByTelegramUserId(telegramUserId);
    }
}
