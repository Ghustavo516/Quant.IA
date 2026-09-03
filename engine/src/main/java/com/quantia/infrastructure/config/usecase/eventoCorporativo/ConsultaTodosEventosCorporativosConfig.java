package com.quantia.infrastructure.config.usecase.eventoCorporativo;

import com.quantia.application.usecase.eventoCorporativo.implementation.ConsultaTodosEventosCorporativosUseCaseImpl;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaTodosEventosCorporativosConfig {

    @Bean
    public ConsultaTodosEventosCorporativosUseCaseImpl consultaTodosEventosCorporativosUseCase(EventoCorporativoDomainService service) {
        return new ConsultaTodosEventosCorporativosUseCaseImpl(service);
    }
}
