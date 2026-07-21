package com.tracker.deepvalue.infrastructure.config.usecase.carteira;

import com.tracker.deepvalue.application.usecase.carteira.implementation.EncerraCarteiraUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaCarteiraConfig {

    @Bean
    public EncerraCarteiraUseCaseImpl deletaCarteiraUseCase(CarteiraDomainService carteiraDomainService){
        return new EncerraCarteiraUseCaseImpl(carteiraDomainService);
    }
}
