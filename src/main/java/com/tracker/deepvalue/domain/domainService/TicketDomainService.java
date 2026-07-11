package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.TicketDomain;

public interface TicketDomainService {

    TicketDomain consultaPorId(Long idTicket);

    TicketDomain cadastraOuAtualizaTicket(TicketDomain domain);

    void deletaTicket(Long idTicket);

}
