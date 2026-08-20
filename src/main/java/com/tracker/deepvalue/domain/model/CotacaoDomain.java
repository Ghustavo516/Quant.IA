package com.tracker.deepvalue.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CotacaoDomain {

    private Long id;
    private AtivoVariavelDomain ativoVariavelDomain;
    private LocalDate data;
    private BigDecimal preco;
}
