package com.quantia.infrastructure.config.usecase.lancamento;

import com.quantia.application.usecase.lancamento.implementation.CadastraLancamentoUseCaseImpl;
import com.quantia.application.usecase.lancamentoRendaFixa.CadastraLancamentoRendaFixaUseCase;
import com.quantia.application.usecase.lancamentoRendaVariavel.CadastraLancamentoRendaVariavelUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraLancamentoConfig {

    @Bean
    public CadastraLancamentoUseCaseImpl cadastraLancamentoUseCase(CadastraLancamentoRendaFixaUseCase rendaFixaUseCase,
                                                                   CadastraLancamentoRendaVariavelUseCase rendaVariavelUseCase,
                                                                   CarteiraDomainService carteiraDomainService,
                                                                   AtivoDomainService ativoDomainService) {
        return new CadastraLancamentoUseCaseImpl(
                rendaFixaUseCase, rendaVariavelUseCase, carteiraDomainService, ativoDomainService);
    }
}
