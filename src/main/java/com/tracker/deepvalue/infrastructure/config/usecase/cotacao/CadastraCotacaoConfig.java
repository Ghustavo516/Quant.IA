package com.tracker.deepvalue.infrastructure.config.usecase.cotacao;

import com.tracker.deepvalue.application.usecase.cotacao.implementation.CadastraCotacaoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraCotacaoConfig {

    @Bean
    public CadastraCotacaoUseCaseImpl cadastraCotacaoUseCase(CotacaoDomainService cotacaoDomainService,
                                                             AtivoDomainService ativoDomainService) {
        return new CadastraCotacaoUseCaseImpl(cotacaoDomainService, ativoDomainService);
    }
}
