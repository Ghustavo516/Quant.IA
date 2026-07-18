package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.application.usecase.ticket.implementation.CadastraTicketUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraTicketConfig {

    @Bean
    public CadastraTicketUseCaseImpl cadastraTicketUseCase(TicketDomainService ticketDomainService){
        return new CadastraTicketUseCaseImpl(ticketDomainService);
    }
}
