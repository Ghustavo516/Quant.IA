package com.tracker.deepvalue.infrastructure.config.usecase.lancamentoRendaVariavel;

import com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.implementation.AtualizaLancamentoRendaVariavelUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaVariavelDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaLancamentoRendaVariavelConfig {

    @Bean
    public AtualizaLancamentoRendaVariavelUseCaseImpl atualizaLancamentoRendaVariavelUseCase(LancamentoRendaVariavelDomainService lancamentoRendaVariavelDomainService) {
        return new AtualizaLancamentoRendaVariavelUseCaseImpl(lancamentoRendaVariavelDomainService);
    }
}
