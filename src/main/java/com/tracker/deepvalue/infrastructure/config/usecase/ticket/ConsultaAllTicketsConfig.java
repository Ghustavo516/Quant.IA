package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.application.usecase.ativo.implementation.ConsultaAllAtivosUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllTicketsConfig {

    @Bean
    public ConsultaAllAtivosUseCaseImpl consultaAllTicketsUseCase(AtivoDomainService ativoDomainService){
        return new ConsultaAllAtivosUseCaseImpl(ativoDomainService);
    }
}
