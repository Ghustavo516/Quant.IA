package com.tracker.deepvalue.infrastructure.config.usecase.meta;

import com.tracker.deepvalue.application.usecase.meta.implementation.ConsultaMetaUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaMetaConfig {

    @Bean
    public ConsultaMetaUseCaseImpl consultaMetaUseCase() {
        return new ConsultaMetaUseCaseImpl();
    }
}
