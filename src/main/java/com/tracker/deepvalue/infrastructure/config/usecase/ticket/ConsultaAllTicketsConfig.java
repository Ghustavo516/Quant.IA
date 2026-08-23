package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.application.usecase.ativo.implementation.ConsultaAllAtivosUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaAllTicketsConfig {

    @Bean
    public ConsultaAllAtivosUseCaseImpl consultaAllTicketsUseCase(TicketDomainService ticketDomainService){
        return new ConsultaAllAtivosUseCaseImpl(ticketDomainService);
    }
}
