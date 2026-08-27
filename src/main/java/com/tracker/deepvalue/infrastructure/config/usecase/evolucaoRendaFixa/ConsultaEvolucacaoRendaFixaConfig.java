package com.tracker.deepvalue.infrastructure.config.usecase.evolucaoRendaFixa;

import com.tracker.deepvalue.application.usecase.evolucaoRendaFixa.implementation.ConsultaEvolucacaoRendaFixaUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.EvolucaoRendaFixaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaEvolucacaoRendaFixaConfig {

    @Bean
    public ConsultaEvolucacaoRendaFixaUseCaseImpl consultaEvolucacaoRendaFixaUseCase(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        return new ConsultaEvolucacaoRendaFixaUseCaseImpl(evolucaoRendaFixaService);
    }
}
