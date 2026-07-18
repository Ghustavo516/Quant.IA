package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.application.usecase.ticket.implementation.ConsultaAllTicketsUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllTicketsConfig {

    @Bean
    public ConsultaAllTicketsUseCaseImpl consultaAllTicketsUseCase(TicketDomainService ticketDomainService){
        return new ConsultaAllTicketsUseCaseImpl(ticketDomainService);
    }
}
