package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.EventoCorporativoGateway;
import com.tracker.deepvalue.domain.domainService.implementations.EventoCorporativoDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventoCorporativoDomainConfig {

    @Bean
    public EventoCorporativoDomainServiceImpl eventoCorporativoDomainService(EventoCorporativoGateway gateway){
        return new EventoCorporativoDomainServiceImpl(gateway);
    }
}
