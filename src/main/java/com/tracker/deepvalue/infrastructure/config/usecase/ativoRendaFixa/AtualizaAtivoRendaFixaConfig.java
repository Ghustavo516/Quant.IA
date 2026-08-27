package com.tracker.deepvalue.infrastructure.config.usecase.ativoRendaFixa;

import com.tracker.deepvalue.application.usecase.ativoRendaFixa.implementation.AtualizaAtivoRendaFixaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoRendaFixaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaAtivoRendaFixaConfig {

    @Bean
    public AtualizaAtivoRendaFixaUseCaseImpl atualizaAtivoRendaFixaUseCase(AtivoRendaFixaDomainService ativoRendaFixaDomainService) {
        return new AtualizaAtivoRendaFixaUseCaseImpl(ativoRendaFixaDomainService);
    }
}
