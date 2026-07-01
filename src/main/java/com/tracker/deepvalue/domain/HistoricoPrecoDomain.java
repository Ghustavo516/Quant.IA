package com.tracker.deepvalue.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class HistoricoPrecoDomain {

    private Long id;
    private BigDecimal valor;
    private OffsetDateTime datahora;
    private TicketDomain ticketDomain;
}
