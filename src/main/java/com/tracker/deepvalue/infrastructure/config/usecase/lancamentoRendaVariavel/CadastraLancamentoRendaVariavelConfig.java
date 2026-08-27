package com.tracker.deepvalue.infrastructure.config.usecase.lancamentoRendaVariavel;

import com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.implementation.CadastraLancamentoRendaVariavelUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaVariavelDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraLancamentoRendaVariavelConfig {

    @Bean
    public CadastraLancamentoRendaVariavelUseCaseImpl cadastraLancamentoRendaVariavelUseCase(LancamentoRendaVariavelDomainService lancamentoRendaVariavelDomainService) {
        return new CadastraLancamentoRendaVariavelUseCaseImpl(lancamentoRendaVariavelDomainService);
    }
}
