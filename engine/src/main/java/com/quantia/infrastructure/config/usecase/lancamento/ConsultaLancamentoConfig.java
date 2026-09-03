package com.quantia.infrastructure.config.usecase.lancamento;

import com.quantia.application.usecase.lancamento.implementation.ConsultaLancamentoUseCaseImpl;
import com.quantia.domain.domainService.LancamentoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaLancamentoConfig {

    @Bean
    public ConsultaLancamentoUseCaseImpl consultaLancamentoUseCase(LancamentoDomainService lancamentoDomainService) {
        return new ConsultaLancamentoUseCaseImpl(lancamentoDomainService);
    }
}
