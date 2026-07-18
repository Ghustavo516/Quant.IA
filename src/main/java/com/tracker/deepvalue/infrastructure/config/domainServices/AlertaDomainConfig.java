package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.AlertaGateway;
import com.tracker.deepvalue.domain.domainService.implementations.AlertaDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AlertaDomainConfig {

    @Bean
    public AlertaDomainServiceImpl alertaDomainService(AlertaGateway alertaGateway){
        return new AlertaDomainServiceImpl(alertaGateway);
    }
}
