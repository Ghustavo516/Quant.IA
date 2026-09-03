package com.quantia.infrastructure.config.usecase.cotacao;

import com.quantia.application.usecase.cotacao.implementation.CadastraCotacaoUseCaseImpl;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.CotacaoDomainService;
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
