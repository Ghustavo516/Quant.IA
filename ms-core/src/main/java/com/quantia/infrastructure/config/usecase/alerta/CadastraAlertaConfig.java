package com.quantia.infrastructure.config.usecase.alerta;

import com.quantia.application.usecase.alerta.implementation.CadastraAlertaUseCaseImpl;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.domainService.AtivoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraAlertaConfig {

    @Bean
    public CadastraAlertaUseCaseImpl cadastraAlertaUseCase(AlertaDomainService alertaDomainService,
                                                           AtivoDomainService ativoDomainService,
                                                           CarteiraDomainService carteiraDomainService) {
        return new CadastraAlertaUseCaseImpl(alertaDomainService, ativoDomainService, carteiraDomainService);
    }
}
