package com.quantia.domain.model;

import com.quantia.domain.enums.TipoVariavelEnum;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtivoVariavelDomain {

    private Long id;

    private String ticket;

    private String nome;

    private TipoVariavelEnum tipo;
}
