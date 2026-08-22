package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.application.usecase.ativo.implementation.DeletaAtivosUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeletaTicketConfig {

    @Bean
    public DeletaAtivosUseCaseImpl deletaTicketUseCase(TicketDomainService ticketDomainService){
        return new DeletaAtivosUseCaseImpl(ticketDomainService);
    }
}
