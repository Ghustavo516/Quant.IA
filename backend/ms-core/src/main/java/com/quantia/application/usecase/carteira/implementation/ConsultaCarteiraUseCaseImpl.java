package com.quantia.application.usecase.carteira.implementation;

import com.quantia.application.usecase.carteira.ConsultaCarteiraUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.CarteiraDomain;
import org.hibernate.service.spi.ServiceException;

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

    @Override
    public CarteiraDomain consultaCarteiraByNome(String nome, Long userId) {

        if (nome == null || nome.isBlank()) {
            throw new ServiceException("Informe um nome de carteira para ser consultada");
        }

        return carteiraDomainService.getByNome(nome, userId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public CarteiraDomain consultaCarteiraByNomeETelegramUser(String nome, Long telegramUserId) {
        if (nome == null || nome.isBlank()) {
            throw new ServiceException("Informe um nome de carteira para ser consultada");
        }
        return carteiraDomainService.getByNomeAndTelegramUserId(nome, telegramUserId)
                .stream()
                .findFirst()
                .orElse(null);
    }
}
