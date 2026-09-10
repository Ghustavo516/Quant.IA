package com.quantia.infrastructure.config.usecase.ativo;

import com.quantia.application.usecase.ativo.implementation.AtualizaAtivoUseCaseImpl;
import com.quantia.application.usecase.ativoRendaFixa.AtualizaAtivoRendaFixaUseCase;
import com.quantia.application.usecase.ativoRendaVariavel.AtualizaAtivoRendaVariavelUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaAtivoConfig {

    @Bean
    public AtualizaAtivoUseCaseImpl atualizaAtivoUseCase(AtualizaAtivoRendaFixaUseCase rendaFixaUseCase,
                                                         AtualizaAtivoRendaVariavelUseCase rendaVariavelUseCase,
                                                         AtivoDomainService ativoDomainService,
                                                         CarteiraDomainService carteiraDomainService) {
        return new AtualizaAtivoUseCaseImpl(rendaFixaUseCase, rendaVariavelUseCase, ativoDomainService, carteiraDomainService);
    }
}
