package com.quantia.infrastructure.config.usecase.lancamento;

import com.quantia.application.usecase.lancamento.implementation.DeletaLancamentoUseCaseImpl;
import com.quantia.domain.domainService.LancamentoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaLancamentoConfig {

    @Bean
    public DeletaLancamentoUseCaseImpl deletaLancamentoUseCase(LancamentoDomainService lancamentoDomainService) {
        return new DeletaLancamentoUseCaseImpl(lancamentoDomainService);
    }
}
