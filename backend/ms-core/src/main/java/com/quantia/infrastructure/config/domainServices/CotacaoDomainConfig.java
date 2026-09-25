package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.CotacaoGateway;
import com.quantia.domain.domainService.implementations.CotacaoDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CotacaoDomainConfig {

    @Bean
    public CotacaoDomainServiceImpl cotacaoDomainService(CotacaoGateway gateway){
        return new CotacaoDomainServiceImpl(gateway);
    }
}
