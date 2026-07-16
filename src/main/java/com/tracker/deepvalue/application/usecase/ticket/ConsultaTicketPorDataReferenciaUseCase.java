package com.tracker.deepvalue.application.usecase.ticket;

import com.tracker.deepvalue.domain.model.TicketDomain;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;

public interface ConsultaTicketPorDataReferenciaUseCase {

   List<TicketDomain> consultaTicketPorDataReferencia(Long idTicket, OffsetDateTime inicioPeriodo, OffsetDateTime fimPeriodo);
}
