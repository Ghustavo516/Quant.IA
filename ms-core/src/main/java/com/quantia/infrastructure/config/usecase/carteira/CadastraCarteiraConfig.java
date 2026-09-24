package com.quantia.infrastructure.config.usecase.carteira;

import com.quantia.application.gateway.CurrentUserGateway;
import com.quantia.application.usecase.carteira.implementation.CadastraCarteiraUseCaseImpl;
import com.quantia.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraCarteiraConfig {

    @Bean
    public CadastraCarteiraUseCaseImpl cadastraCarteiraUseCase(CarteiraDomainService carteiraDomainService,
                                                               CurrentUserGateway currentUserGateway) {

        return new CadastraCarteiraUseCaseImpl(carteiraDomainService, currentUserGateway);
    }
}
