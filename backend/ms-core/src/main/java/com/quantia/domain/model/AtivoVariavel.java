package com.quantia.domain.model;

import com.quantia.domain.enums.TipoVariavelEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtivoVariavel extends Ativo {

    private TipoVariavelEnum tipo;
}
