package com.tracker.deepvalue.infrastructure.config.usecase.eventoCorporativo;

import com.tracker.deepvalue.application.usecase.eventoCorporativo.implementation.ConsultaEventoCorporativoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaEventoCorporativoConfig {

    @Bean
    public ConsultaEventoCorporativoUseCaseImpl consultaEventoCorporativoUseCase(EventoCorporativoDomainService eventoCorporativoDomainService) {
        return new ConsultaEventoCorporativoUseCaseImpl(eventoCorporativoDomainService);
    }
}
