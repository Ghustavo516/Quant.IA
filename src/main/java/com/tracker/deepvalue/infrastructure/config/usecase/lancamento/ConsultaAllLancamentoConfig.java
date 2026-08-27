package com.tracker.deepvalue.infrastructure.config.usecase.lancamento;

import com.tracker.deepvalue.application.usecase.lancamento.implementation.ConsultaTodosLancamentoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.LancamentoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllLancamentoConfig {

    @Bean
    public ConsultaTodosLancamentoUseCaseImpl consultaAllLancamentoUseCase(LancamentoDomainService lancamentoDomainService) {
        return new ConsultaTodosLancamentoUseCaseImpl(lancamentoDomainService);
    }
}
