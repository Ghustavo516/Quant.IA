package com.quantia.infrastructure.config.usecase.alerta;

import com.quantia.application.usecase.alerta.implementation.DeletaAlertaUseCaseImpl;
import com.quantia.domain.domainService.AlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaAlertaConfig {

    @Bean
    public DeletaAlertaUseCaseImpl deletaAlertaUseCase(AlertaDomainService alertaDomainService) {
        return new DeletaAlertaUseCaseImpl(alertaDomainService);
    }
}
