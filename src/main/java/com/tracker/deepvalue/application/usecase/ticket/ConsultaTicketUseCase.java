package com.tracker.deepvalue.application.usecase.ticket;

import com.tracker.deepvalue.domain.model.TicketDomain;

public interface ConsultaTicketUseCase {

    TicketDomain consultaPorId(Long id);
}
