package com.quantia.infrastructure.config.usecase.lancamento;

import com.quantia.application.usecase.lancamento.implementation.AtualizaLancamentoUseCaseImpl;
import com.quantia.application.usecase.lancamentoRendaFixa.AtualizaLancamentoRendaFixaUseCase;
import com.quantia.application.usecase.lancamentoRendaVariavel.AtualizaLancamentoRendaVariavelUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaLancamentoConfig {

    @Bean
    public AtualizaLancamentoUseCaseImpl atualizaLancamentoUseCase(AtualizaLancamentoRendaFixaUseCase rendaFixaUseCase,
                                                                   AtualizaLancamentoRendaVariavelUseCase rendaVariavelUseCase) {
        return new AtualizaLancamentoUseCaseImpl(rendaFixaUseCase, rendaVariavelUseCase);
    }
}
