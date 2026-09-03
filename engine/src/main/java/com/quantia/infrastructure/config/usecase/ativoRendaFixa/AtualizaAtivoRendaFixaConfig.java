package com.quantia.infrastructure.config.usecase.ativoRendaFixa;

import com.quantia.application.usecase.ativoRendaFixa.implementation.AtualizaAtivoRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.AtivoRendaFixaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaAtivoRendaFixaConfig {

    @Bean
    public AtualizaAtivoRendaFixaUseCaseImpl atualizaAtivoRendaFixaUseCase(AtivoRendaFixaDomainService ativoRendaFixaDomainService) {
        return new AtualizaAtivoRendaFixaUseCaseImpl(ativoRendaFixaDomainService);
    }
}
