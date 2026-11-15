package com.quantia.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class CotacaoDomain {

    private Long id;
    private AtivoVariavelDomain ativo;
    private BigDecimal preco;
    private Date data;
    private String fonte;
}
