package com.tracker.deepvalue.infrastructure.config.usecase.historico;

import com.tracker.deepvalue.application.usecase.historico.implementation.CadastraHistoricoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraHistoricoConfig {

    @Bean
    public CadastraHistoricoUseCaseImpl cadastraHistoricoUseCase(HistoricoPrecoDomainService historicoPrecoDomainService){
        return new CadastraHistoricoUseCaseImpl(historicoPrecoDomainService);
    }
}
