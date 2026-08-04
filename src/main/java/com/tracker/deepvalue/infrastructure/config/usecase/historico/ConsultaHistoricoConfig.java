package com.tracker.deepvalue.infrastructure.config.usecase.historico;

import com.tracker.deepvalue.application.usecase.historico.implementation.ConsultaHistoricoUseCaseImpl;
import com.tracker.deepvalue.domain.domainService.HistoricoPrecoDomainService;
import com.tracker.deepvalue.domain.domainService.TicketDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultaHistoricoConfig {

    @Bean
    public ConsultaHistoricoUseCaseImpl consultaHistoricoUseCase(HistoricoPrecoDomainService historicoPrecoDomainService,
                                                                 TicketDomainService ticketDomainService) {
        return new ConsultaHistoricoUseCaseImpl(historicoPrecoDomainService, ticketDomainService);
    }
}
