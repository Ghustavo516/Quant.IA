package com.tracker.deepvalue.infrastructure.config.usecase.regraAlerta;

import com.tracker.deepvalue.application.usecase.regraAlerta.implementation.CadastraRegraAlertaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraRegraAlertaConfig {

    @Bean
    public CadastraRegraAlertaUseCaseImpl cadastraRegraAlertaUseCase(RegraAlertaDomainService regraAlertaDomainService) {
        return new CadastraRegraAlertaUseCaseImpl(regraAlertaDomainService);
    }
}
