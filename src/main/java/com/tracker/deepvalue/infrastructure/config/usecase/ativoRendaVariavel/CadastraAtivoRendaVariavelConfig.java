package com.tracker.deepvalue.infrastructure.config.usecase.ativoRendaVariavel;

import com.tracker.deepvalue.application.usecase.ativoRendaVariavel.implementation.CadastraAtivoRendaVariavelUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoRendaVariavelDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraAtivoRendaVariavelConfig {

    @Bean
    public CadastraAtivoRendaVariavelUseCaseImpl cadastraAtivoRendaVariavelUseCase(AtivoRendaVariavelDomainService ativoRendaVariavelDomainService) {
        return new CadastraAtivoRendaVariavelUseCaseImpl(ativoRendaVariavelDomainService);
    }
}
