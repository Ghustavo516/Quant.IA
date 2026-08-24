package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.CategoriaEnum;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public abstract class AtivoDomain {

    private Long id;
    private String nome;
    private BigDecimal precoAtual;
    private CategoriaEnum categoriaEnum;
    private CarteiraDomain carteiraDomain;

    public boolean isVariavel() {
        return CategoriaEnum.VARIAVEL.equals(categoriaEnum);
    }

    public boolean isRendaFixa() {
        return CategoriaEnum.RENDA_FIXA.equals(categoriaEnum);
    }
}
