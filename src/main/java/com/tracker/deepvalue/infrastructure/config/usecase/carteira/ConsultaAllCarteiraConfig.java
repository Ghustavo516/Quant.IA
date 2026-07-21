package com.tracker.deepvalue.infrastructure.config.usecase.carteira;

import com.tracker.deepvalue.application.usecase.carteira.implementation.ConsultaAllCarteirasUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllCarteiraConfig {

    @Bean
    public ConsultaAllCarteirasUseCaseImpl consultaAllCarteirasUseCase(CarteiraDomainService carteiraDomainService){
        return new ConsultaAllCarteirasUseCaseImpl(carteiraDomainService);
    }
}
