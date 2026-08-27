package com.tracker.deepvalue.infrastructure.config.usecase.lancamento;

import com.tracker.deepvalue.application.usecase.lancamento.implementation.DeletaLancamentoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.LancamentoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaLancamentoConfig {

    @Bean
    public DeletaLancamentoUseCaseImpl deletaLancamentoUseCase(LancamentoDomainService lancamentoDomainService) {
        return new DeletaLancamentoUseCaseImpl(lancamentoDomainService);
    }
}
