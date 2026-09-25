package com.quantia.infrastructure.config.usecase.lancamentoRendaVariavel;

import com.quantia.application.usecase.lancamentoRendaVariavel.implementation.CadastraLancamentoRendaVariavelUseCaseImpl;
import com.quantia.domain.domainService.LancamentoRendaVariavelDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraLancamentoRendaVariavelConfig {

    @Bean
    public CadastraLancamentoRendaVariavelUseCaseImpl cadastraLancamentoRendaVariavelUseCase(LancamentoRendaVariavelDomainService lancamentoRendaVariavelDomainService) {
        return new CadastraLancamentoRendaVariavelUseCaseImpl(lancamentoRendaVariavelDomainService);
    }
}
