package com.quantia.ms_usuario.infrastructure.config.usecase;

import com.quantia.ms_usuario.application.gateway.SecretKeyGenerator;
import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.implementation.UpdateUserUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UpdateUserConfig {

    @Bean
    UpdateUserUseCaseImpl updateUser(SecretKeyGenerator secretKeyGenerator, UserGateway userGateway){
        return new UpdateUserUseCaseImpl(secretKeyGenerator, userGateway);
    }
}
