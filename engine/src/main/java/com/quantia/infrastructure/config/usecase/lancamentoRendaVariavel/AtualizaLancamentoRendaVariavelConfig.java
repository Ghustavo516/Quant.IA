package com.quantia.infrastructure.config.usecase.lancamentoRendaVariavel;

import com.quantia.application.usecase.lancamentoRendaVariavel.implementation.AtualizaLancamentoRendaVariavelUseCaseImpl;
import com.quantia.domain.domainService.LancamentoRendaVariavelDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaLancamentoRendaVariavelConfig {

    @Bean
    public AtualizaLancamentoRendaVariavelUseCaseImpl atualizaLancamentoRendaVariavelUseCase(LancamentoRendaVariavelDomainService lancamentoRendaVariavelDomainService) {
        return new AtualizaLancamentoRendaVariavelUseCaseImpl(lancamentoRendaVariavelDomainService);
    }
}
