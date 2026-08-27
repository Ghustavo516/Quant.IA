package com.tracker.deepvalue.infrastructure.config.usecase.evolucaoRendaFixa;

import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.implementation.DeletaEvolucaoRendaFixaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaEvolucaoRendaFixaConfig {

    @Bean
    public DeletaEvolucaoRendaFixaUseCaseImpl deletaEvolucaoRendaFixaUseCase(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        return new DeletaEvolucaoRendaFixaUseCaseImpl(evolucaoRendaFixaService);
    }
}
