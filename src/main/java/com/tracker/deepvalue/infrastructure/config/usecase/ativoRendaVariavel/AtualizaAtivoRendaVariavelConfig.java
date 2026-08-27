package com.tracker.deepvalue.infrastructure.config.usecase.ativoRendaVariavel;

import com.tracker.deepvalue.application.usecase.ativoRendaVariavel.implementation.AtualizaAtivoRendaVariavelUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoRendaVariavelDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaAtivoRendaVariavelConfig {

    @Bean
    public AtualizaAtivoRendaVariavelUseCaseImpl atualizaAtivoRendaVariavelUseCase(AtivoRendaVariavelDomainService ativoRendaVariavelDomainService) {
        return new AtualizaAtivoRendaVariavelUseCaseImpl(ativoRendaVariavelDomainService);
    }
}
