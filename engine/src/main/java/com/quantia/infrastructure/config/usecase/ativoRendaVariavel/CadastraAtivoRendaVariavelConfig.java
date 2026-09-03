package com.quantia.infrastructure.config.usecase.ativoRendaVariavel;

import com.quantia.application.usecase.ativoRendaVariavel.implementation.CadastraAtivoRendaVariavelUseCaseImpl;
import com.quantia.domain.domainService.AtivoRendaVariavelDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraAtivoRendaVariavelConfig {

    @Bean
    public CadastraAtivoRendaVariavelUseCaseImpl cadastraAtivoRendaVariavelUseCase(AtivoRendaVariavelDomainService ativoRendaVariavelDomainService) {
        return new CadastraAtivoRendaVariavelUseCaseImpl(ativoRendaVariavelDomainService);
    }
}
