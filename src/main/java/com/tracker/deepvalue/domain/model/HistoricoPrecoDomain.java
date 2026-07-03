package com.tracker.deepvalue.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class HistoricoPrecoDomain {

    private Long id;
    private BigDecimal valor;
    private OffsetDateTime datahora;
    private TicketDomain ticketDomain;
}
