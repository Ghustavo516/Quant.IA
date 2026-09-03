package com.quantia.infrastructure.config.usecase.meta;

import com.quantia.application.usecase.meta.implementation.CadastraMetaUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraMetaConfig {

    @Bean
    public CadastraMetaUseCaseImpl cadastraMetaUseCase() {
        return new CadastraMetaUseCaseImpl();
    }
}
