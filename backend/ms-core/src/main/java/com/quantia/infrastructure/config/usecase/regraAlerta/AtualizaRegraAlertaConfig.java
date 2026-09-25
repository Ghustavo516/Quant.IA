package com.quantia.infrastructure.config.usecase.regraAlerta;

import com.quantia.application.usecase.regraAlerta.implementation.AtualizaRegraAlertaUseCaseImpl;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaRegraAlertaConfig {

    @Bean
    public AtualizaRegraAlertaUseCaseImpl atualizaRegraAlertaUseCase(RegraAlertaDomainService regraAlertaDomainService) {
        return new AtualizaRegraAlertaUseCaseImpl(regraAlertaDomainService);
    }
}
