package com.quantia.infrastructure.config.usecase.lancamento;

import com.quantia.application.usecase.lancamento.implementation.ConsultaTodosLancamentoUseCaseImpl;
import com.quantia.domain.domainService.LancamentoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllLancamentoConfig {

    @Bean
    public ConsultaTodosLancamentoUseCaseImpl consultaAllLancamentoUseCase(LancamentoDomainService lancamentoDomainService) {
        return new ConsultaTodosLancamentoUseCaseImpl(lancamentoDomainService);
    }
}
