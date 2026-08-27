package com.tracker.deepvalue.infrastructure.config.usecase.meta;

import com.tracker.deepvalue.application.usecase.meta.implementation.AtualizaMetaUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaMetaConfig {

    @Bean
    public AtualizaMetaUseCaseImpl atualizaMetaUseCase() {
        return new AtualizaMetaUseCaseImpl();
    }
}
