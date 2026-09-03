package com.quantia.infrastructure.config.usecase.alerta;

import com.quantia.application.usecase.alerta.implementation.ConsultaAllAlertaUseCaseImpl;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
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
