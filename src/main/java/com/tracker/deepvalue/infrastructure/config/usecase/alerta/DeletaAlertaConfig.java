package com.tracker.deepvalue.infrastructure.config.usecase.alerta;

import com.tracker.deepvalue.application.usecase.alerta.implementation.DeletaAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaAlertaConfig {

    @Bean
    public DeletaAlertaUseCaseImpl deletaAlertaUseCase(AlertaDomainService alertaDomainService) {
        return new DeletaAlertaUseCaseImpl(alertaDomainService);
    }
}
