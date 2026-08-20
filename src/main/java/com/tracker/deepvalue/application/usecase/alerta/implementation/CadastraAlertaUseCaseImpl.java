package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.CadastraAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

public class CadastraAlertaUseCaseImpl implements CadastraAlertaUseCase {

    private final AlertaDomainService alertaDomainService;
    private final CarteiraDomainService carteiraDomainService;
    private final TicketDomainService ticketDomainService;

    public CadastraAlertaUseCaseImpl(AlertaDomainService alertaDomainService,
                                     CarteiraDomainService carteiraDomainService,
                                     TicketDomainService ticketDomainService) {
        this.alertaDomainService = alertaDomainService;
        this.carteiraDomainService = carteiraDomainService;
        this.ticketDomainService = ticketDomainService;
    }

    @Override
    public void cadastraAlerta(Long idCarteira, AlertaDomain domain) {
        CarteiraDomain carteira = carteiraDomainService.consultaPorId(idCarteira);
        AtivoDomain ticket = ticketDomainService.consultaPorId(domain.getAtivoDomain().getId());

        domain.setCarteiraDomain(carteira);
        domain.setAtivoDomain(ticket);
        domain.setStatusAlertaEnum(StatusAlertaEnum.ATIVO);

        alertaDomainService.cadastraOuAtualizaAlerta(domain);
    }
}
