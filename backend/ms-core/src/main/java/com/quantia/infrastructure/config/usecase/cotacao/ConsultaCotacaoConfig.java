package com.quantia.infrastructure.config.usecase.cotacao;

import com.quantia.application.usecase.cotacao.implementation.ConsultaCotacaoUseCaseImpl;
import com.quantia.domain.domainService.CotacaoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaCotacaoConfig {

    @Bean
    public ConsultaCotacaoUseCaseImpl consultaCotacaoUseCase(CotacaoDomainService cotacaoDomainService) {
        return new ConsultaCotacaoUseCaseImpl(cotacaoDomainService);
    }
}
