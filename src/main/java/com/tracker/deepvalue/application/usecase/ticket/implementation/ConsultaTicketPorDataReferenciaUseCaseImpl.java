package com.tracker.deepvalue.application.usecase.ticket.implementation;

import com.tracker.deepvalue.application.usecase.ticket.ConsultaTicketPorDataReferenciaUseCase;
import com.tracker.deepvalue.domain.model.TicketDomain;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;

public class ConsultaTicketPorDataReferenciaUseCaseImpl implements ConsultaTicketPorDataReferenciaUseCase {

    @Override
    public List<TicketDomain> consultaTicketPorDataReferencia(Long idTicket, OffsetDateTime inicioPeriodo, OffsetDateTime fimPeriodo) {
        return List.of();
    }
}
