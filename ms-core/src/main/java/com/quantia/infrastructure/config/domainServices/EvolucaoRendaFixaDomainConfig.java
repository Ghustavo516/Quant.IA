package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.EvolucaoRendaFixaGateway;
import com.quantia.domain.domainService.implementations.EvolucaoRendaFixaDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvolucaoRendaFixaDomainConfig {

    @Bean
    public EvolucaoRendaFixaDomainServiceImpl evolucaoRendaFixaDomainService(EvolucaoRendaFixaGateway gateway){
        return new EvolucaoRendaFixaDomainServiceImpl(gateway);
    }
}
