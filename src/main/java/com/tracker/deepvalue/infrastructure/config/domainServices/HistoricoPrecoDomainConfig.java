package com.tracker.deepvalue.infrastructure.config.domainServices;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HistoricoPrecoDomainConfig {

    @Bean
    public HistoricoPrecoDomainServiceImpl historicoPrecoDomainService(HistoricoPrecoGateway historicoPrecoGateway){
        return new HistoricoPrecoDomainServiceImpl(historicoPrecoGateway);
    }
}
