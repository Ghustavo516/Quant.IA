package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.TicketGateway;
import com.tracker.deepvalue.domain.domainService.implementations.TicketDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TicketDomainConfig {

    @Bean
    public TicketDomainServiceImpl ticketDomainService(TicketGateway ticketGateway){
        return new TicketDomainServiceImpl(ticketGateway);
    }
}
