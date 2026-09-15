package com.quantia.ms_usuario.infrastructure.config.usecase;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.implementation.ListUsersUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ListUsersConfig {

    @Bean
    ListUsersUseCaseImpl listUsers(UserGateway userGateway){
        return new ListUsersUseCaseImpl(userGateway);
    }
}
