package com.tracker.deepvalue.domain.model;

import java.math.BigDecimal;

public class AlertaDomain {

    private Long id;
    private CarteiraDomain carteiraDomain;
    private TicketDomain ticketDomain;
    private BigDecimal precoAlvo;
    private String condicao;
    private String status;
}
