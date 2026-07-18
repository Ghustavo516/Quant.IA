package com.tracker.deepvalue.infrastructure.config.usecase.alerta;

import com.tracker.deepvalue.application.usecase.alerta.implementation.CadastraAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraAlertaConfig {

    @Bean
    CadastraAlertaUseCaseImpl cadastraAlertaUseCase(AlertaDomainService alertaDomainService){
        return new CadastraAlertaUseCaseImpl(alertaDomainService);
    }
}
