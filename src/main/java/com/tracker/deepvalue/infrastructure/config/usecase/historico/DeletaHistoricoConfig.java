package com.tracker.deepvalue.infrastructure.config.usecase.historico;

import com.tracker.deepvalue.application.usecase.historico.implementation.DeletaHistoricoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaHistoricoConfig {

    @Bean
    public DeletaHistoricoUseCaseImpl deletaHistoricoUseCase(HistoricoPrecoDomainService historicoPrecoDomainService){
        return new DeletaHistoricoUseCaseImpl(historicoPrecoDomainService);
    }
}
