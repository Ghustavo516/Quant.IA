package com.tracker.deepvalue.infrastructure.config.usecase.alerta;

import com.tracker.deepvalue.application.usecase.alerta.implementation.CadastraAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraAlertaConfig {

    @Bean
    public CadastraAlertaUseCaseImpl cadastraAlertaUseCase(AlertaDomainService alertaDomainService,
                                                           CarteiraDomainService carteiraDomainService,
                                                           TicketDomainService ticketDomainService) {
        return new CadastraAlertaUseCaseImpl(alertaDomainService, carteiraDomainService, ticketDomainService);
    }
}
