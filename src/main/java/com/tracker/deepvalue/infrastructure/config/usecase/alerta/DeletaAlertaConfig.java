package com.tracker.deepvalue.infrastructure.config.usecase.alerta;

import com.tracker.deepvalue.application.usecase.alerta.implementation.DeletaAlertaUseCaseImpĺ;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaAlertaConfig {

    @Bean
    public DeletaAlertaUseCaseImpĺ deletaAlertaUseCaseImpĺ(AlertaDomainService alertaDomainService){
        return new DeletaAlertaUseCaseImpĺ(alertaDomainService);
    }
}
