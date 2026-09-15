package com.quantia.ms_usuario.infrastructure.config.usecase;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.implementation.DeleteUserUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeleteUserConfig {

    @Bean
    DeleteUserUseCaseImpl deleteUser(UserGateway userGateway){
        return new DeleteUserUseCaseImpl(userGateway);
    }
}
