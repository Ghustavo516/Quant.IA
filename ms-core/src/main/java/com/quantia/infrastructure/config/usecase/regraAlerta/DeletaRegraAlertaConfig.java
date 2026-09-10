package com.quantia.infrastructure.config.usecase.regraAlerta;

import com.quantia.application.usecase.regraAlerta.implementation.DeletaRegraAlertaUseCaseImpl;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaRegraAlertaConfig {

    @Bean
    public DeletaRegraAlertaUseCaseImpl deletaRegraAlertaUseCase(RegraAlertaDomainService regraAlertaDomainService) {
        return new DeletaRegraAlertaUseCaseImpl(regraAlertaDomainService);
    }
}
