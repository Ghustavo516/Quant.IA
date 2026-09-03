package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.LancamentoRendaVariavelGateway;
import com.quantia.domain.domainService.implementations.LancamentoRendaVariavelDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LancamentoRendaVariavelDomainConfig {

    @Bean
    public LancamentoRendaVariavelDomainServiceImpl lancamentoRendaVariavelDomainService(LancamentoRendaVariavelGateway gateway) {
        return new LancamentoRendaVariavelDomainServiceImpl(gateway);
    }
}
