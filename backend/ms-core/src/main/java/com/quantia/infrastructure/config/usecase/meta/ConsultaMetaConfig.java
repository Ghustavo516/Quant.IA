package com.quantia.infrastructure.config.usecase.meta;

import com.quantia.application.usecase.meta.implementation.ConsultaMetaUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaMetaConfig {

    @Bean
    public ConsultaMetaUseCaseImpl consultaMetaUseCase() {
        return new ConsultaMetaUseCaseImpl();
    }
}
