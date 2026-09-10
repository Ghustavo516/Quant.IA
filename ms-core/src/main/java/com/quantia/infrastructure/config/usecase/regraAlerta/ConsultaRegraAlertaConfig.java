package com.quantia.infrastructure.config.usecase.regraAlerta;

import com.quantia.application.usecase.regraAlerta.implementation.ConsultaRegraAlertaUseCaseImpl;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaRegraAlertaConfig {

    @Bean
    public ConsultaRegraAlertaUseCaseImpl consultaRegraAlertaUseCase(RegraAlertaDomainService regraAlertaDomainService) {
        return new ConsultaRegraAlertaUseCaseImpl(regraAlertaDomainService);
    }
}
