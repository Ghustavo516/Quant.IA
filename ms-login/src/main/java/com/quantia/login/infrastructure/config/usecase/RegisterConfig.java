package com.quantia.login.infrastructure.config.usecase;

import com.quantia.login.application.port.out.UserGateway;
import com.quantia.login.application.usecase.implementation.RegisterUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RegisterConfig {

    @Bean
    public RegisterUseCaseImpl RegisterConfig(UserGateway userGateway) {
        return new RegisterUseCaseImpl(userGateway);
    }
}
