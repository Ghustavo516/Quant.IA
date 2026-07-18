package com.tracker.deepvalue.infrastructure.config.usecase.carteira;

import com.tracker.deepvalue.application.usecase.carteira.implementation.ConsultaCarteiraUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaCarteiraConfig {

    @Bean
    public ConsultaCarteiraUseCaseImpl consultaCarteiraUseCase(CarteiraDomainService carteiraDomainService){
        return new ConsultaCarteiraUseCaseImpl(carteiraDomainService);
    }
}
