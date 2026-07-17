package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.TicketDomain;

import java.util.List;

public interface TicketDomainService {

    TicketDomain consultaPorId(Long idTicket);

    List<TicketDomain> consultaAllTickets();

    TicketDomain cadastraOuAtualizaTicket(TicketDomain domain);

    void deletaTicket(TicketDomain ticketDomain);
}
