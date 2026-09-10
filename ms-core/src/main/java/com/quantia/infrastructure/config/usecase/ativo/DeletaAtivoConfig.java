package com.quantia.infrastructure.config.usecase.ativo;

import com.quantia.application.usecase.ativo.implementation.DeletaAtivosUseCaseImpl;
import com.quantia.domain.domainService.AtivoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaAtivoConfig {

    @Bean
    public DeletaAtivosUseCaseImpl deletaTicketUseCase(AtivoDomainService ativoDomainService){
        return new DeletaAtivosUseCaseImpl(ativoDomainService);
    }
}
