package com.quantia.domain.model;

import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RegraAlertaDomain {

    private Long id;
    private BigDecimal valorAlvo;
    private TipoCondicaoAlertaEnum tipoCondicaoAlertaEnum;
}
