package com.quantia.login.infrastructure.config.usecase;

import com.quantia.login.application.usecase.implementation.SessionUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SessionTokenConfig {

    @Bean
    public SessionUseCaseImpl sessionToken(){
        return new SessionUseCaseImpl();
    }
}
