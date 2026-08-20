package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.IndexadorEnum;
import com.tracker.deepvalue.domain.enums.TipoRendaFixaEnum;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LancamentoRendaFixaDomain extends LancamentoDomain{

    private Long id;
    private TipoRendaFixaEnum tipoRendaFixaEnum;
    private IndexadorEnum indexadorEnum;
    private BigDecimal valorAplicado;
}
