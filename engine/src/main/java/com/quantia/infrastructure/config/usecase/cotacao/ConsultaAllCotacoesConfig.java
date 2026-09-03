package com.quantia.infrastructure.config.usecase.cotacao;

import com.quantia.application.usecase.cotacao.implementation.ConsultaTodosCotacoesUseCaseImpl;
import com.quantia.domain.domainService.CotacaoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllCotacoesConfig {

    @Bean
    public ConsultaTodosCotacoesUseCaseImpl consultaAllCotacoesUseCase(CotacaoDomainService cotacaoDomainService) {
        return new ConsultaTodosCotacoesUseCaseImpl(cotacaoDomainService);
    }
}
