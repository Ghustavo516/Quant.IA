package com.tracker.deepvalue.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
public class HistoricoPrecoDomain {

    private Long id;
    private BigDecimal valor;
    private OffsetDateTime datahora;
    private TicketDomain ticketDomain;
}
