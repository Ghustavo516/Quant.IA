package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.AtivoGateway;
import com.tracker.deepvalue.domain.domainService.implementations.AtivoDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TicketDomainConfig {

    @Bean
    public AtivoDomainServiceImpl ticketDomainService(AtivoGateway ativoGateway){
        return new AtivoDomainServiceImpl(ativoGateway);
    }
}
