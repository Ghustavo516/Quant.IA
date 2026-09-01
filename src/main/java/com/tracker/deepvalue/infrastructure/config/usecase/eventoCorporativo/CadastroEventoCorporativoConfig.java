package com.tracker.deepvalue.infrastructure.config.usecase.eventoCorporativo;

import com.tracker.deepvalue.application.usecase.eventoCorporativo.implementation.CadastroEventoCorporativoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastroEventoCorporativoConfig {

    @Bean
    public CadastroEventoCorporativoUseCaseImpl cadastroEventoCorporativoUseCase(EventoCorporativoDomainService eventoCorporativoDomainService,
                                                                                 AtivoDomainService ativoDomainService) {
        return new CadastroEventoCorporativoUseCaseImpl(eventoCorporativoDomainService, ativoDomainService);
    }
}
