package com.quantia.infrastructure.config.usecase.ativoRendaFixa;

import com.quantia.application.usecase.ativoRendaFixa.implementation.CadastraAtivoRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.AtivoRendaFixaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraAtivoRendaFixaConfig {

    @Bean
    public CadastraAtivoRendaFixaUseCaseImpl cadastraAtivoRendaFixaUseCase(AtivoRendaFixaDomainService ativoRendaFixaDomainService) {
        return new CadastraAtivoRendaFixaUseCaseImpl(ativoRendaFixaDomainService);
    }
}
