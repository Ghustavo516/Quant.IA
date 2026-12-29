package com.quantia.domain.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class CotacaoDomain {

    private Long id;
    private String ativo;
    private BigDecimal preco;
    private Date data;
    private String fonte;
    private String moeda = "BRL";
    private String bolsa;
    private String fusoHorario = "America/Sao_Paulo";
    private String unidade = "MOEDA";

    public CotacaoDomain(String ativo, BigDecimal preco, Date data, String fonte) {
        this.ativo = ativo;
        this.preco = preco;
        this.data = data;
        this.fonte = fonte;
    }
}
