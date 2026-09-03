package com.quantia.infrastructure.config.usecase.lancamentoRendaFixa;

import com.quantia.application.usecase.lancamentoRendaFixa.implementation.AtualizaLancamentoRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.LancamentoRendaFixaDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaLancamentoRendaFixaConfig {

    @Bean
    public AtualizaLancamentoRendaFixaUseCaseImpl atualizaLancamentoRendaFixaUseCase(LancamentoRendaFixaDomainService lancamentoRendaFixaDomainService) {
        return new AtualizaLancamentoRendaFixaUseCaseImpl(lancamentoRendaFixaDomainService);
    }
}
