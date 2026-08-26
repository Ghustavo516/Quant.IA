package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.CotacaoGateway;
import com.tracker.deepvalue.domain.domainService.implementations.CotacaoDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CotacaoDomainConfig {

    @Bean
    public CotacaoDomainServiceImpl cotacaoDomainService(CotacaoGateway gateway){
        return new CotacaoDomainServiceImpl(gateway);
    }
}
