package com.quantia.infrastructure.config.usecase.eventoCorporativo;

import com.quantia.application.usecase.eventoCorporativo.implementation.CadastroEventoCorporativoUseCaseImpl;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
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
