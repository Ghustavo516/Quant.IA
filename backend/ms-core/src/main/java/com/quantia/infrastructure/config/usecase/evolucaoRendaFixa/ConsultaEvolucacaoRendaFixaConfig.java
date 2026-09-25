package com.quantia.infrastructure.config.usecase.evolucaoRendaFixa;

import com.quantia.application.usecase.evolucaoRendaFixa.implementation.ConsultaEvolucacaoRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaEvolucacaoRendaFixaConfig {

    @Bean
    public ConsultaEvolucacaoRendaFixaUseCaseImpl consultaEvolucacaoRendaFixaUseCase(EvolucaoRendaFixaService evolucaoRendaFixaService) {
        return new ConsultaEvolucacaoRendaFixaUseCaseImpl(evolucaoRendaFixaService);
    }
}
