package com.tracker.deepvalue.infrastructure.config.usecase.ativoRendaFixa;

import com.tracker.deepvalue.application.usecase.ativoRendaFixa.implementation.CadastraAtivoRendaFixaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoRendaFixaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraAtivoRendaFixaConfig {

    @Bean
    public CadastraAtivoRendaFixaUseCaseImpl cadastraAtivoRendaFixaUseCase(AtivoRendaFixaDomainService ativoRendaFixaDomainService) {
        return new CadastraAtivoRendaFixaUseCaseImpl(ativoRendaFixaDomainService);
    }
}
