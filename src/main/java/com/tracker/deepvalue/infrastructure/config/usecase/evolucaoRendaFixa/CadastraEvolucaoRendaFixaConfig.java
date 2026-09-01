package com.tracker.deepvalue.infrastructure.config.usecase.evolucaoRendaFixa;

import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.implementation.CadastraEvolucaoRendaFixaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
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
