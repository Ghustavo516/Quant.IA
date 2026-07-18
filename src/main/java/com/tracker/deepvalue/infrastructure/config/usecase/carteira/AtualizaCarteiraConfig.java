package com.tracker.deepvalue.infrastructure.config.usecase.carteira;

import com.tracker.deepvalue.application.usecase.carteira.implementation.AtualizaCarteiraUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaCarteiraConfig {

    @Bean
    public AtualizaCarteiraUseCaseImpl atualizaCarteiraUseCase(CarteiraDomainService carteiraDomainService){
        return new AtualizaCarteiraUseCaseImpl(carteiraDomainService);
    }
}
