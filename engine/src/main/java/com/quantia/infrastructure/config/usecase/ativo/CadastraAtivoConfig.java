package com.quantia.infrastructure.config.usecase.ativo;

import com.quantia.application.usecase.ativo.implementation.CadastraAtivoUseCaseImpl;
import com.quantia.application.usecase.ativoRendaFixa.CadastraAtivoRendaFixaUseCase;
import com.quantia.application.usecase.ativoRendaVariavel.CadastraAtivoRendaVariavelUseCase;
import com.quantia.domain.domainService.CarteiraDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraAtivoConfig {

    @Bean
    public CadastraAtivoUseCaseImpl cadastraAtivoUseCase(CadastraAtivoRendaFixaUseCase rendaFixaUseCase,
                                                         CadastraAtivoRendaVariavelUseCase rendaVariavelUseCase,
                                                         CarteiraDomainService carteiraDomainService) {
        return new CadastraAtivoUseCaseImpl(rendaFixaUseCase, rendaVariavelUseCase, carteiraDomainService);
    }
}
