package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.CarteiraGateway;
import com.quantia.domain.domainService.implementations.CarteiraDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CarteiraDomainConfig {

    @Bean
    public CarteiraDomainServiceImpl carteiraDomainService(CarteiraGateway carteiraGateway){
        return new CarteiraDomainServiceImpl(carteiraGateway);
    }
}
