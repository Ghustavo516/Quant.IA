package com.tracker.deepvalue.infrastructure.config.usecase.regraAlerta;

import com.tracker.deepvalue.application.usecase.regraAlerta.implementation.AtualizaRegraAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaRegraAlertaConfig {

    @Bean
    public AtualizaRegraAlertaUseCaseImpl atualizaRegraAlertaUseCase(RegraAlertaDomainService regraAlertaDomainService) {
        return new AtualizaRegraAlertaUseCaseImpl(regraAlertaDomainService);
    }
}
