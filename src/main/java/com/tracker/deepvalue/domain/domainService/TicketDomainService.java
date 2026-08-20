package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;

public interface TicketDomainService {

    AtivoDomain consultaPorId(Long idTicket);

    List<AtivoDomain> consultaAllTickets();

    AtivoDomain cadastraOuAtualizaTicket(AtivoDomain domain);

    void deletaTicket(AtivoDomain ativoDomain);
}
