package com.quantia.infrastructure.config.usecase.evolucaoRendaFixa;

import com.quantia.application.usecase.evolucaoRendaFixa.implementation.AtualizaEvolucaoRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaEvolucaoRendaFixaConfig {

    @Bean
    public AtualizaEvolucaoRendaFixaUseCaseImpl atualizaEvolucaoRendaFixaUseCase(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        return new AtualizaEvolucaoRendaFixaUseCaseImpl(evolucaoRendaFixaService);
    }
}
