package com.tracker.deepvalue.domain;

import java.math.BigDecimal;

public class AlertaDomain {

    private Long id;
    private CarteiraDomain carteiraDomain;
    private TicketDomain ticketDomain;
    private BigDecimal precoAlvo;
    private String condicao;
    private String status;
}
