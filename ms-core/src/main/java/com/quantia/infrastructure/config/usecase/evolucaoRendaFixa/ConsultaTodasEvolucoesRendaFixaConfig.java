package com.quantia.infrastructure.config.usecase.evolucaoRendaFixa;

import com.quantia.application.usecase.evolucaoRendaFixa.implementation.ConsultaTodasEvolucoesRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaTodasEvolucoesRendaFixaConfig {

    @Bean
    public ConsultaTodasEvolucoesRendaFixaUseCaseImpl consultaTodasEvolucoesRendaFixaUseCase(EvolucaoRendaFixaService service) {
        return new ConsultaTodasEvolucoesRendaFixaUseCaseImpl(service);
    }
}
