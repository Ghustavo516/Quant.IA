package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.application.usecase.ativo.implementation.ConsultaTodosAtivosUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllTicketsConfig {

    @Bean
    public ConsultaTodosAtivosUseCaseImpl consultaAllTicketsUseCase(TicketDomainService ticketDomainService){
        return new ConsultaTodosAtivosUseCaseImpl(ticketDomainService);
    }
}
