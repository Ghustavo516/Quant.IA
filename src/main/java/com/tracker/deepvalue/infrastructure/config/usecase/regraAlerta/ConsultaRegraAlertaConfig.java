package com.tracker.deepvalue.infrastructure.config.usecase.regraAlerta;

import com.tracker.deepvalue.application.usecase.regraAlerta.implementation.ConsultaRegraAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaRegraAlertaConfig {

    @Bean
    public ConsultaRegraAlertaUseCaseImpl consultaRegraAlertaUseCase(RegraAlertaDomainService regraAlertaDomainService) {
        return new ConsultaRegraAlertaUseCaseImpl(regraAlertaDomainService);
    }
}
