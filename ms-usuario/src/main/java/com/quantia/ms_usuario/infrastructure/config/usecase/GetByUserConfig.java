package com.quantia.ms_usuario.infrastructure.config.usecase;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.implementation.GetUserUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GetByUserConfig {

    @Bean
    GetUserUseCaseImpl getUser(UserGateway userGateway){
        return new GetUserUseCaseImpl(userGateway);
    }
}
