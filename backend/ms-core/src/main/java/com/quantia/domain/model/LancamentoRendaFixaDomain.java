package com.quantia.domain.model;

import com.quantia.domain.enums.IndexadorEnum;
import com.quantia.domain.enums.TipoRendaFixaEnum;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class LancamentoRendaFixaDomain extends LancamentoDomain {

    private TipoRendaFixaEnum tipoRendaFixaEnum;
    private IndexadorEnum indexadorEnum;
    private BigDecimal valorAplicado;
}
