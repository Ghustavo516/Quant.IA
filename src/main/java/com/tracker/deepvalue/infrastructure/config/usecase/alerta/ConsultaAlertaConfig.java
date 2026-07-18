package com.tracker.deepvalue.infrastructure.config.usecase.alerta;

import com.tracker.deepvalue.application.usecase.alerta.implementation.ConsultaAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAlertaConfig {

    @Bean
    public ConsultaAlertaUseCaseImpl consultaAlertaUseCase(AlertaDomainService alertaDomainService){
        return new ConsultaAlertaUseCaseImpl(alertaDomainService);
    }
}
