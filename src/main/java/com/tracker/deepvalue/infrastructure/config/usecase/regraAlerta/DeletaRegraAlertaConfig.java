package com.tracker.deepvalue.infrastructure.config.usecase.regraAlerta;

import com.tracker.deepvalue.application.usecase.regraAlerta.implementation.DeletaRegraAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaRegraAlertaConfig {

    @Bean
    public DeletaRegraAlertaUseCaseImpl deletaRegraAlertaUseCase(RegraAlertaDomainService regraAlertaDomainService) {
        return new DeletaRegraAlertaUseCaseImpl(regraAlertaDomainService);
    }
}
