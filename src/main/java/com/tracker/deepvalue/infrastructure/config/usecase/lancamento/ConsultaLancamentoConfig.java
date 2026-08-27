package com.tracker.deepvalue.infrastructure.config.usecase.lancamento;

import com.tracker.deepvalue.application.usecase.lancamento.implementation.ConsultaLancamentoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.LancamentoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaLancamentoConfig {

    @Bean
    public ConsultaLancamentoUseCaseImpl consultaLancamentoUseCase(LancamentoDomainService lancamentoDomainService) {
        return new ConsultaLancamentoUseCaseImpl(lancamentoDomainService);
    }
}
