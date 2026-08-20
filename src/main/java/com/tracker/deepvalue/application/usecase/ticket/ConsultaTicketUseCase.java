package com.tracker.deepvalue.application.usecase.ticket;

import com.tracker.deepvalue.domain.model.AtivoDomain;

public interface ConsultaTicketUseCase {

    AtivoDomain consultaPorId(Long id);
}
