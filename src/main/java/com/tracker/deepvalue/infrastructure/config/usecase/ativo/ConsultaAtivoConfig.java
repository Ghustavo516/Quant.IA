package com.tracker.deepvalue.infrastructure.config.usecase.ativo;

import com.tracker.deepvalue.application.usecase.ativo.implementation.ConsultaAtivosUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAtivoConfig {

    @Bean
    public ConsultaAtivosUseCaseImpl consultaTicketUseCase(AtivoDomainService ativoDomainService){
        return new ConsultaAtivosUseCaseImpl(ativoDomainService);
    }
}
