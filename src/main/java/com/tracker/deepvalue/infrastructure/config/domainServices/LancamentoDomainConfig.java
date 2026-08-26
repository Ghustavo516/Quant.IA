package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.LancamentoGateway;
import com.tracker.deepvalue.domain.domainService.implementations.LancamentoDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LancamentoDomainConfig {

    @Bean
    public LancamentoDomainServiceImpl lancamentoDomainService(LancamentoGateway gateway){
        return new LancamentoDomainServiceImpl(gateway);
    }
}
