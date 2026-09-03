package com.quantia.infrastructure.config.usecase.carteira;

import com.quantia.application.usecase.carteira.implementation.ConsultaCarteiraUseCaseImpl;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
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
