package com.quantia.infrastructure.config.usecase.cotacao;

import com.quantia.application.usecase.cotacao.implementation.DeletaCotacaoUseCaseImpl;
import com.quantia.domain.domainService.CotacaoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaCotacaoConfig {

    @Bean
    public DeletaCotacaoUseCaseImpl deletaCotacaoUseCase(CotacaoDomainService cotacaoDomainService) {
        return new DeletaCotacaoUseCaseImpl(cotacaoDomainService);
    }
}
