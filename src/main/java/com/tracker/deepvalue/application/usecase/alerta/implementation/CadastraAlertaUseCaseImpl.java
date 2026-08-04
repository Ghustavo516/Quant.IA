package com.tracker.deepvalue.application.usecase.alerta.implementation;

import com.tracker.deepvalue.application.usecase.alerta.CadastraAlertaUseCase;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.domain.model.TicketDomain;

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
        TicketDomain ticket = ticketDomainService.consultaPorId(domain.getTicketDomain().getId());

        domain.setCarteiraDomain(carteira);
        domain.setTicketDomain(ticket);
        domain.setStatusAlertaEnum(StatusAlertaEnum.ATIVO);

        alertaDomainService.cadastraOuAtualizaAlerta(domain);
    }
}
