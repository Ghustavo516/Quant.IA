package com.tracker.deepvalue.infrastructure.config.usecase.alerta;

import com.tracker.deepvalue.application.usecase.alerta.implementation.AtualizaAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaAlertaConfig {

    @Bean
    public AtualizaAlertaUseCaseImpl atualizaAlertaUseCase(AlertaDomainService alertaDomainService){
        return new AtualizaAlertaUseCaseImpl(alertaDomainService);
    }
}
