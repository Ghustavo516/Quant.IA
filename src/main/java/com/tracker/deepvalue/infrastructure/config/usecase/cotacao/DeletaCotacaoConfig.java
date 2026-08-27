package com.tracker.deepvalue.infrastructure.config.usecase.cotacao;

import com.tracker.deepvalue.application.usecase.cotacao.implementation.DeletaCotacaoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaCotacaoConfig {

    @Bean
    public DeletaCotacaoUseCaseImpl deletaCotacaoUseCase(CotacaoDomainService cotacaoDomainService) {
        return new DeletaCotacaoUseCaseImpl(cotacaoDomainService);
    }
}
