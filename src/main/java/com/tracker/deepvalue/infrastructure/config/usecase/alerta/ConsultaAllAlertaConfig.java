package com.tracker.deepvalue.infrastructure.config.usecase.alerta;

import com.tracker.deepvalue.application.usecase.alerta.implementation.ConsultaAllAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllAlertaConfig {

    @Bean
    public ConsultaAllAlertaUseCaseImpl consultaAllAlertaUseCase(AlertaDomainService alertaDomainService,
                                                                 CarteiraDomainService carteiraDomainService) {
        return new ConsultaAllAlertaUseCaseImpl(alertaDomainService, carteiraDomainService);
    }
}
