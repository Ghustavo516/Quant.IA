package com.quantia.infrastructure.config.usecase.evolucaoRendaFixa;

import com.quantia.application.usecase.evolucaoRendaFixa.implementation.DeletaEvolucaoRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaEvolucaoRendaFixaConfig {

    @Bean
    public DeletaEvolucaoRendaFixaUseCaseImpl deletaEvolucaoRendaFixaUseCase(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        return new DeletaEvolucaoRendaFixaUseCaseImpl(evolucaoRendaFixaService);
    }
}
