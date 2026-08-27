package com.tracker.deepvalue.infrastructure.config.usecase.cotacao;

import com.tracker.deepvalue.application.usecase.cotacao.implementation.ConsultaCotacaoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaCotacaoConfig {

    @Bean
    public ConsultaCotacaoUseCaseImpl consultaCotacaoUseCase(CotacaoDomainService cotacaoDomainService) {
        return new ConsultaCotacaoUseCaseImpl(cotacaoDomainService);
    }
}
