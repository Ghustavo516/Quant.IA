package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.TipoEventoEnum;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class EventoCorporativoDomain {

    private Long id;
    private AtivoVariavelDomain ativoVariavelDomain;
    private TipoEventoEnum tipoEventoEnum;
    private LocalDate data;
    private BigDecimal valor;
}
