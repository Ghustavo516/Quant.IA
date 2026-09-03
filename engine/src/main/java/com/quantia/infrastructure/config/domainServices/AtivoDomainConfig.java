package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.AtivoGateway;
import com.quantia.domain.domainService.implementations.AtivoDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtivoDomainConfig {

    @Bean
    public AtivoDomainServiceImpl ticketDomainService(AtivoGateway ativoGateway){
        return new AtivoDomainServiceImpl(ativoGateway);
    }
}
