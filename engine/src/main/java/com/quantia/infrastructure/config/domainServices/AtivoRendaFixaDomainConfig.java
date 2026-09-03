package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.AtivoRendaFixaGateway;
import com.quantia.domain.domainService.implementations.AtivoRendaFixaDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtivoRendaFixaDomainConfig {

    @Bean
    public AtivoRendaFixaDomainServiceImpl ativoRendaFixaDomainService(AtivoRendaFixaGateway gateway){
        return new AtivoRendaFixaDomainServiceImpl(gateway);
    }
}
