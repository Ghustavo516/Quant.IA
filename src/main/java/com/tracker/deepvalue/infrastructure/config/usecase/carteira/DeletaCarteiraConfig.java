package com.tracker.deepvalue.infrastructure.config.usecase.carteira;

import com.tracker.deepvalue.application.usecase.carteira.implementation.DeletaCarteiraUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaCarteiraConfig {

    @Bean
    public DeletaCarteiraUseCaseImpl deletaCarteiraUseCase(CarteiraDomainService carteiraDomainService){
        return new DeletaCarteiraUseCaseImpl(carteiraDomainService);
    }
}
