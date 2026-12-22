package com.quantia.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class CarteiraDomain {

    private Long id;
    private String nome;
    private Date dataCriacao;
    private List<AtivoPosicaoVariavelDomain> ativoPosicaoVariavelList;
}
