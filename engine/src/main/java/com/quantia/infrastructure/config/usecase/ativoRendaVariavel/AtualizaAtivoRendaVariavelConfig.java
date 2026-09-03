package com.quantia.infrastructure.config.usecase.ativoRendaVariavel;

import com.quantia.application.usecase.ativoRendaVariavel.implementation.AtualizaAtivoRendaVariavelUseCaseImpl;
import com.quantia.domain.domainService.AtivoRendaVariavelDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaAtivoRendaVariavelConfig {

    @Bean
    public AtualizaAtivoRendaVariavelUseCaseImpl atualizaAtivoRendaVariavelUseCase(AtivoRendaVariavelDomainService ativoRendaVariavelDomainService) {
        return new AtualizaAtivoRendaVariavelUseCaseImpl(ativoRendaVariavelDomainService);
    }
}
