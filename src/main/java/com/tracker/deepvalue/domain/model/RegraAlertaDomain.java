package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegraAlertaDomain {

    private Long id;
    private TipoCondicaoAlertaEnum tipoCondicaoAlertaEnum;
    private String parametros;
}
