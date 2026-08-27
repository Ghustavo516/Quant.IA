package com.tracker.deepvalue.infrastructure.config.usecase.lancamentoRendaFixa;

import com.tracker.deepvalue.application.usecase.lancamentoRendaFixa.implementation.CadastraLancamentoRendaFixaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaFixaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraLancamentoRendaFixaConfig {

    @Bean
    public CadastraLancamentoRendaFixaUseCaseImpl cadastraLancamentoRendaFixaUseCase(LancamentoRendaFixaDomainService lancamentoRendaFixaDomainService) {
        return new CadastraLancamentoRendaFixaUseCaseImpl(lancamentoRendaFixaDomainService);
    }
}
