package com.tracker.deepvalue.infrastructure.config.usecase.eventoCorporativo;

import com.tracker.deepvalue.application.usecase.eventoCorporativo.implementation.AtualizaEventoCorporativoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaEventoCorporativoConfig {

    @Bean
    public AtualizaEventoCorporativoUseCaseImpl atualizaEventoCorporativoUseCase(EventoCorporativoDomainService service) {
        return new AtualizaEventoCorporativoUseCaseImpl(service);
    }
}
