package com.quantia.infrastructure.config.usecase.lancamento;

import com.quantia.application.usecase.lancamento.implementation.CadastraLancamentoUseCaseImpl;
import com.quantia.application.usecase.lancamentoRendaFixa.CadastraLancamentoRendaFixaUseCase;
import com.quantia.application.usecase.lancamentoRendaVariavel.CadastraLancamentoRendaVariavelUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraLancamentoConfig {

    @Bean
    public CadastraLancamentoUseCaseImpl cadastraLancamentoUseCase(CadastraLancamentoRendaFixaUseCase rendaFixaUseCase,
                                                                   CadastraLancamentoRendaVariavelUseCase rendaVariavelUseCase) {
        return new CadastraLancamentoUseCaseImpl(rendaFixaUseCase, rendaVariavelUseCase);
    }
}
