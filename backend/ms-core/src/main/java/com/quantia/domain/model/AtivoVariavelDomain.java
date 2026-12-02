package com.quantia.domain.model;

import com.quantia.domain.enums.TipoVariavelEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtivoVariavelDomain extends AtivoDomain {

    private TipoVariavelEnum tipo;
}
