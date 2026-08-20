package com.tracker.deepvalue.domain.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class LancamentoVariavelDomain extends LancamentoDomain {

    private BigDecimal quantidade;
    private BigDecimal precoUnitario;
}
