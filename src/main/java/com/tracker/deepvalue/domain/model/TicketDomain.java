package com.tracker.deepvalue.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
public class TicketDomain {

    private Long id;
    private String nome;
    private BigDecimal precoAtual;
}
