package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaTicketConfig {

    @Bean
    public AtualizaTicketUseCaseImpl atualizaTicketUseCase(AtivoDomainService ativoDomainService){
        return new AtualizaTicketUseCaseImpl(ativoDomainService);
    }
}
