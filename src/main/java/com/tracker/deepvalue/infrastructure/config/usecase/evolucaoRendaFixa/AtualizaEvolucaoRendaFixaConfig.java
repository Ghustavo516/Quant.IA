package com.tracker.deepvalue.infrastructure.config.usecase.evolucaoRendaFixa;

import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.implementation.AtualizaEvolucaoRendaFixaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaEvolucaoRendaFixaConfig {

    @Bean
    public AtualizaEvolucaoRendaFixaUseCaseImpl atualizaEvolucaoRendaFixaUseCase(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        return new AtualizaEvolucaoRendaFixaUseCaseImpl(evolucaoRendaFixaService);
    }
}
