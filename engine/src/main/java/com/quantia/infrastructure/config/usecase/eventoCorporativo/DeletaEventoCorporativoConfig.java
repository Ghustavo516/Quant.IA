package com.quantia.infrastructure.config.usecase.eventoCorporativo;

import com.quantia.application.usecase.eventoCorporativo.implementation.DeletaEventoCorporativoUseCaseImpl;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaEventoCorporativoConfig {

    @Bean
    public DeletaEventoCorporativoUseCaseImpl deletaEventoCorporativoUseCase(EventoCorporativoDomainService service) {
        return new DeletaEventoCorporativoUseCaseImpl(service);
    }
}
