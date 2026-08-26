package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.AtivoRendaVariavelGateway;
import com.tracker.deepvalue.domain.domainService.implementations.AtivoRendaVariavelDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtivoRendaVariavelDomainConfig {

    @Bean
    public AtivoRendaVariavelDomainServiceImpl ativoRendaVariavelDomainService(AtivoRendaVariavelGateway gateway){
        return new AtivoRendaVariavelDomainServiceImpl(gateway);
    }
}
