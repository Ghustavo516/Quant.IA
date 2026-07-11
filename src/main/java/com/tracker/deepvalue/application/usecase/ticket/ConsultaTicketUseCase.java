package com.tracker.deepvalue.application.usecase.ticket;

import com.tracker.deepvalue.domain.model.TicketDomain;

import java.util.Optional;

public interface ConsultaTicketUseCase {

    Optional<TicketDomain> consultaPorId(Long id);
}
