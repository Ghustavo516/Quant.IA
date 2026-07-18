package com.tracker.deepvalue.infrastructure.config.usecase.carteira;

import com.tracker.deepvalue.application.usecase.carteira.implementation.CadastraCarteiraUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraCarteiraConfig {

    @Bean
    public CadastraCarteiraUseCaseImpl cadastraCarteiraUseCase(CarteiraDomainService carteiraDomainService){
        return new CadastraCarteiraUseCaseImpl(carteiraDomainService);
    }
}
