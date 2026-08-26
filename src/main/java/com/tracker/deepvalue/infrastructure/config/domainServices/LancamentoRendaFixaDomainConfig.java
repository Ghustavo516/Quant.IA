package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.LancamentoRendaFixaGateway;
import com.tracker.deepvalue.domain.domainService.implementations.LancamentoRendaFixaDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LancamentoRendaFixaDomainConfig {

    @Bean
    public LancamentoRendaFixaDomainServiceImpl lancamentoRendaFixaDomainService(LancamentoRendaFixaGateway gateway){
        return new LancamentoRendaFixaDomainServiceImpl(gateway);
    }
}
