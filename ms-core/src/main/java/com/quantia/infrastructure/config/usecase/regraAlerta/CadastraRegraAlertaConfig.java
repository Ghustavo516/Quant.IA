package com.quantia.infrastructure.config.usecase.regraAlerta;

import com.quantia.application.usecase.regraAlerta.implementation.CadastraRegraAlertaUseCaseImpl;
import com.quantia.domain.domainService.RegraAlertaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraRegraAlertaConfig {

    @Bean
    public CadastraRegraAlertaUseCaseImpl cadastraRegraAlertaUseCase(RegraAlertaDomainService regraAlertaDomainService) {
        return new CadastraRegraAlertaUseCaseImpl(regraAlertaDomainService);
    }
}
