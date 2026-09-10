package com.quantia.infrastructure.config.usecase.alerta;

import com.quantia.application.usecase.alerta.implementation.AtualizaAlertaUseCaseImpl;
import com.quantia.domain.domainService.AlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaAlertaConfig {

    @Bean
    public AtualizaAlertaUseCaseImpl atualizaAlertaUseCase(AlertaDomainService alertaDomainService){
        return new AtualizaAlertaUseCaseImpl(alertaDomainService);
    }
}
