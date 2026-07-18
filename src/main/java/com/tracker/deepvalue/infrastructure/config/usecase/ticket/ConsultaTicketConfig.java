package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.application.usecase.ticket.implementation.ConsultaTicketUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaTicketConfig {

    @Bean
    public ConsultaTicketUseCaseImpl consultaTicketUseCase(TicketDomainService ticketDomainService){
        return new ConsultaTicketUseCaseImpl(ticketDomainService);
    }
}
