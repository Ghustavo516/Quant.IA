package com.quantia.infrastructure.config.usecase.alerta;

import com.quantia.application.usecase.alerta.implementation.ConsultaAlertaUseCaseImpl;
import com.quantia.domain.domainService.AlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAlertaConfig {

    @Bean
    public ConsultaAlertaUseCaseImpl consultaAlertaUseCase(AlertaDomainService alertaDomainService){
        return new ConsultaAlertaUseCaseImpl(alertaDomainService);
    }
}
