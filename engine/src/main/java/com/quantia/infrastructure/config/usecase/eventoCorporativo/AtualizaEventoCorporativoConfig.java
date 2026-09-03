package com.quantia.infrastructure.config.usecase.eventoCorporativo;

import com.quantia.application.usecase.eventoCorporativo.implementation.AtualizaEventoCorporativoUseCaseImpl;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaEventoCorporativoConfig {

    @Bean
    public AtualizaEventoCorporativoUseCaseImpl atualizaEventoCorporativoUseCase(EventoCorporativoDomainService service) {
        return new AtualizaEventoCorporativoUseCaseImpl(service);
    }
}
