package com.quantia.infrastructure.config.usecase.carteira;

import com.quantia.application.gateway.CurrentUserGateway;
import com.quantia.application.usecase.carteira.implementation.ConsultaAllCarteirasUseCaseImpl;
import com.quantia.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllCarteiraConfig {

    @Bean
    public ConsultaAllCarteirasUseCaseImpl consultaAllCarteirasUseCase(CarteiraDomainService carteiraDomainService,
                                                                       CurrentUserGateway currentUserGateway) {
        return new ConsultaAllCarteirasUseCaseImpl(carteiraDomainService, currentUserGateway);
    }
}
