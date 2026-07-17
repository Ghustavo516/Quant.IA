package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.TicketDomain;
import java.util.List;
import java.util.Optional;

public interface TicketGateway {

    Optional<TicketDomain> buscaTicket(Long id);

    List<TicketDomain> buscaTodosTickets();

    TicketDomain saveOrUpdate(TicketDomain ticketDomain);

    void delete(TicketDomain ticketDomain);
}
