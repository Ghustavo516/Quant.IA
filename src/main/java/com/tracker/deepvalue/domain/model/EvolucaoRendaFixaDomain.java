package com.tracker.deepvalue.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class EvolucaoRendaFixaDomain {

    private Long id;
    private AtivoRendaFixaDomain ativoRendaFixaDomain;
    private LocalDate data;
    private BigDecimal valorAtualizado;
}
