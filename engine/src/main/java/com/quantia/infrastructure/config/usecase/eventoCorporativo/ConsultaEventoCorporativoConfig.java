package com.quantia.infrastructure.config.usecase.eventoCorporativo;

import com.quantia.application.usecase.eventoCorporativo.implementation.ConsultaEventoCorporativoUseCaseImpl;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaEventoCorporativoConfig {

    @Bean
    public ConsultaEventoCorporativoUseCaseImpl consultaEventoCorporativoUseCase(EventoCorporativoDomainService eventoCorporativoDomainService) {
        return new ConsultaEventoCorporativoUseCaseImpl(eventoCorporativoDomainService);
    }
}
