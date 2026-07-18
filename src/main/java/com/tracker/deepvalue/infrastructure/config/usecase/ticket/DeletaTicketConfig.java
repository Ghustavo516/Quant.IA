package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.application.usecase.ticket.implementation.DeletaTicketUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaTicketConfig {

    @Bean
    public DeletaTicketUseCaseImpl deletaTicketUseCase(TicketDomainService ticketDomainService){
        return new DeletaTicketUseCaseImpl(ticketDomainService);
    }
}
