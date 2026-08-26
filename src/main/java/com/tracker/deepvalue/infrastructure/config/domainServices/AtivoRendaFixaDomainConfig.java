package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.AtivoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.implementations.AtivoRendaFixaDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtivoRendaFixaDomainConfig {

    @Bean
    public AtivoRendaFixaDomainServiceImpl ativoRendaFixaDomainService(AtivoRendaFixaGateway gateway){
        return new AtivoRendaFixaDomainServiceImpl(gateway);
    }
}
