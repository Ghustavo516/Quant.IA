package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.EvolucaoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.implementations.EvolucaoRendaFixaDomainService;
import com.tracker.deepvalue.infrastructure.database.implementaions.EvolucaoRendaFixaGatewayImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvolucaoRendaFixaDomainConfig {

    @Bean
    public EvolucaoRendaFixaDomainService evolucaoRendaFixaDomainService(EvolucaoRendaFixaGateway gateway){
        return new EvolucaoRendaFixaGatewayImpl(gateway)
    }
}
