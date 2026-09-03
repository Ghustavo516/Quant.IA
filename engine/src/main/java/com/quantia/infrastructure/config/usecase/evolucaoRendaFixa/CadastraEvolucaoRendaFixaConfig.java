package com.quantia.infrastructure.config.usecase.evolucaoRendaFixa;

import com.quantia.application.usecase.evolucaoRendaFixa.implementation.CadastraEvolucaoRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastraEvolucaoRendaFixaConfig {

    @Bean
    public CadastraEvolucaoRendaFixaUseCaseImpl cadastraEvolucaoRendaFixaUseCase(EvolucaoRendaFixaService evolucaoRendaFixaService,
                                                                                 AtivoDomainService ativoDomainService) {
        return new CadastraEvolucaoRendaFixaUseCaseImpl(evolucaoRendaFixaService, ativoDomainService);
    }
}
