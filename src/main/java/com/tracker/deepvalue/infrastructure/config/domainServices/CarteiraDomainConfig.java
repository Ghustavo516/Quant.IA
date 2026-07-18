package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.CarteiraGateway;
import com.tracker.deepvalue.domain.domainService.implementations.CarteiraDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CarteiraDomainConfig {

    @Bean
    public CarteiraDomainServiceImpl carteiraDomainService(CarteiraGateway carteiraGateway){
        return new CarteiraDomainServiceImpl(carteiraGateway);
    }
}
