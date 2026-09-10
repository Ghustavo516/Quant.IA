package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.EventoCorporativoGateway;
import com.quantia.domain.domainService.implementations.EventoCorporativoDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventoCorporativoDomainConfig {

    @Bean
    public EventoCorporativoDomainServiceImpl eventoCorporativoDomainService(EventoCorporativoGateway gateway){
        return new EventoCorporativoDomainServiceImpl(gateway);
    }
}
