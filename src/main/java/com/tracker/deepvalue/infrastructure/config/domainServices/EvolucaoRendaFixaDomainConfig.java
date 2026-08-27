package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.EvolucaoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.implementations.EvolucaoRendaFixaDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvolucaoRendaFixaDomainConfig {

    @Bean
    public EvolucaoRendaFixaDomainServiceImpl evolucaoRendaFixaDomainService(EvolucaoRendaFixaGateway gateway){
        return new EvolucaoRendaFixaDomainServiceImpl(gateway);
    }
}
