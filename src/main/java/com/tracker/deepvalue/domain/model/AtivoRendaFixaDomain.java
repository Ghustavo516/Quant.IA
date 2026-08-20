package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.IndexadorEnum;
import com.tracker.deepvalue.domain.enums.TipoRendaFixaEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AtivoRendaFixaDomain {

    private Long id;
    private TipoRendaFixaEnum tipoRendaFixaEnum;
    private IndexadorEnum indexadorEnum;
    private Integer taxaContratada;
    private LocalDate dataVencimento;
}
