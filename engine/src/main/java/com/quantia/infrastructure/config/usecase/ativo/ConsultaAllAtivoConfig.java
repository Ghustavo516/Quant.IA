package com.quantia.infrastructure.config.usecase.ativo;

import com.quantia.application.usecase.ativo.implementation.ConsultaAllAtivosUseCaseImpl;
import com.quantia.domain.domainService.AtivoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllAtivoConfig {

    @Bean
    public ConsultaAllAtivosUseCaseImpl consultaAllTicketsUseCase(AtivoDomainService ativoDomainService){
        return new ConsultaAllAtivosUseCaseImpl(ativoDomainService);
    }
}
