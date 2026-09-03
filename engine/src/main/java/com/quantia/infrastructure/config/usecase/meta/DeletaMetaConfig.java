package com.quantia.infrastructure.config.usecase.meta;

import com.quantia.application.usecase.meta.implementation.DeletaMetaUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaMetaConfig {

    @Bean
    public DeletaMetaUseCaseImpl deletaMetaUseCase() {
        return new DeletaMetaUseCaseImpl();
    }
}
