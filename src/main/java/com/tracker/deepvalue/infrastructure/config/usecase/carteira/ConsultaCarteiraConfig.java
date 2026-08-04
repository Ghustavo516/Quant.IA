package com.tracker.deepvalue.infrastructure.config.usecase.carteira;

import com.tracker.deepvalue.application.usecase.carteira.implementation.ConsultaCarteiraUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AlertaDomainService;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaCarteiraConfig {

    @Bean
    public ConsultaCarteiraUseCaseImpl consultaCarteiraUseCase(CarteiraDomainService carteiraDomainService,
                                                               AlertaDomainService alertaDomainService) {
        return new ConsultaCarteiraUseCaseImpl(carteiraDomainService, alertaDomainService);
    }
}
