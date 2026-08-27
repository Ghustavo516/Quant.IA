package com.tracker.deepvalue.infrastructure.config.usecase.lancamentoRendaFixa;

import com.tracker.deepvalue.application.usecase.lancamentoRendaFixa.implementation.AtualizaLancamentoRendaFixaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaFixaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaLancamentoRendaFixaConfig {

    @Bean
    public AtualizaLancamentoRendaFixaUseCaseImpl atualizaLancamentoRendaFixaUseCase(LancamentoRendaFixaDomainService lancamentoRendaFixaDomainService) {
        return new AtualizaLancamentoRendaFixaUseCaseImpl(lancamentoRendaFixaDomainService);
    }
}
