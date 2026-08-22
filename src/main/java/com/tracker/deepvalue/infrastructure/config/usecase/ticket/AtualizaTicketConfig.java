package com.tracker.deepvalue.infrastructure.config.usecase.ticket;

import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AtualizaTicketConfig {

    @Bean
    public AtualizaTicketUseCaseImpl atualizaTicketUseCase(TicketDomainService ticketDomainService){
        return new AtualizaTicketUseCaseImpl(ticketDomainService);
    }
}
