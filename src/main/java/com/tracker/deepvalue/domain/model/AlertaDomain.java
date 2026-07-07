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
    private TicketDomain ativo;
    private BigDecimal precoAlvo;
    private CondicaoEnum condicao;
    private StatusAlertaEnum status;
    private LocalDate dataCriacao;
}
