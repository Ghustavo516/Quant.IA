package com.quantia.infrastructure.config.usecase.ativo;

import com.quantia.application.usecase.ativo.implementation.ConsultaAtivosUseCaseImpl;
import com.quantia.domain.domainService.AtivoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAtivoConfig {

    @Bean
    public ConsultaAtivosUseCaseImpl consultaTicketUseCase(AtivoDomainService ativoDomainService){
        return new ConsultaAtivosUseCaseImpl(ativoDomainService);
    }
}
