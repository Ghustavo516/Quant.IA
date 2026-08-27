package com.tracker.deepvalue.infrastructure.config.usecase.ativo;

import com.tracker.deepvalue.application.usecase.ativo.implementation.DeletaAtivosUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaAtivoConfig {

    @Bean
    public DeletaAtivosUseCaseImpl deletaTicketUseCase(AtivoDomainService ativoDomainService){
        return new DeletaAtivosUseCaseImpl(ativoDomainService);
    }
}
