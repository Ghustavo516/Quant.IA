package com.quantia.infrastructure.config.usecase.carteira;

import com.quantia.application.usecase.carteira.implementation.EncerraCarteiraUseCaseImpl;
import com.quantia.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaCarteiraConfig {

    @Bean
    public EncerraCarteiraUseCaseImpl deletaCarteiraUseCase(CarteiraDomainService carteiraDomainService){
        return new EncerraCarteiraUseCaseImpl(carteiraDomainService);
    }
}
