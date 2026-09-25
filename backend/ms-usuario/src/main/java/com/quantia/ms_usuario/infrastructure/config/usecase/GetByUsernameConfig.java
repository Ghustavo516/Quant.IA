package com.quantia.ms_usuario.infrastructure.config.usecase;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.implementation.GetByUsernameUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GetByUsernameConfig {

    @Bean
    GetByUsernameUseCaseImpl getByUsername(UserGateway userGateway){
        return new GetByUsernameUseCaseImpl(userGateway);
    }
}
