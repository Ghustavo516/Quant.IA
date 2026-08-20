package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.TipoVariavelEnum;
import lombok.Getter;
import lombok.EqualsAndHashCode;
import lombok.Setter;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class AtivoVariavelDomain extends AtivoDomain {

    private String codigo;
    private TipoVariavelEnum tipoVariavelEnum;
    private String setor;
}
