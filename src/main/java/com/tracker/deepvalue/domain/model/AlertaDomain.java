package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.CondicaoEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class AlertaDomain {

    private Long id;
//    private TicketDomain ticketDomain;
//    private CarteiraDomain carteiraDomain;
    private BigDecimal precoAlvo;
    private CondicaoEnum condicaoEnum;
    private StatusAlertaEnum statusAlertaEnum;
//    private LocalDate dataCriacao;
}
