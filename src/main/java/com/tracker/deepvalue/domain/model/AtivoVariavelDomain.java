package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.TipoVariavelEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtivoVariavelDomain {

    private Long id;
    private String codigo;
    private TipoVariavelEnum tipoVariavelEnum;
    private String setor;
}
