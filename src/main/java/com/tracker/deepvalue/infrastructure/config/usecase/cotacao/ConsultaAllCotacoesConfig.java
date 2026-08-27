package com.tracker.deepvalue.infrastructure.config.usecase.cotacao;

import com.tracker.deepvalue.application.usecase.cotacao.implementation.ConsultaTodosCotacoesUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CotacaoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllCotacoesConfig {

    @Bean
    public ConsultaTodosCotacoesUseCaseImpl consultaAllCotacoesUseCase(CotacaoDomainService cotacaoDomainService) {
        return new ConsultaTodosCotacoesUseCaseImpl(cotacaoDomainService);
    }
}
