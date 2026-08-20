package com.tracker.deepvalue.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class EventoCorporativoDomain {

    private Long id;
    private AtivoDomain ativoDomain;
    private LocalDate data;
    private BigDecimal valor;
}
