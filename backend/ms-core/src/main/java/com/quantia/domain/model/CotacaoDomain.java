package com.quantia.domain.model;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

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

    public CotacaoDomain(String ativo, BigDecimal preco, Date data, String fonte) {
        this.ativo = ativo;
        this.preco = preco;
        this.data = data;
        this.fonte = fonte;
    }
}
