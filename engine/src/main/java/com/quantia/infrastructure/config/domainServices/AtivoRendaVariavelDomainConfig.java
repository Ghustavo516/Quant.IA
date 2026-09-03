package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.AtivoRendaVariavelGateway;
import com.quantia.domain.domainService.implementations.AtivoRendaVariavelDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtivoRendaVariavelDomainConfig {

    @Bean
    public AtivoRendaVariavelDomainServiceImpl ativoRendaVariavelDomainService(AtivoRendaVariavelGateway gateway){
        return new AtivoRendaVariavelDomainServiceImpl(gateway);
    }
}
