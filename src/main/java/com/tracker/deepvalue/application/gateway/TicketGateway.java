package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.AtivoDomain;

import java.util.List;
import java.util.Optional;

public interface TicketGateway {

    Optional<AtivoDomain> buscaTicket(Long id);

    List<AtivoDomain> buscaTodosTickets();

    AtivoDomain saveOrUpdate(AtivoDomain ativoDomain);

    void delete(AtivoDomain ativoDomain);
}
