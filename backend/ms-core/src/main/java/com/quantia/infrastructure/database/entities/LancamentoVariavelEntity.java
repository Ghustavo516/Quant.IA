package com.quantia.infrastructure.database.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "lancamento_var")
@PrimaryKeyJoinColumn(name = "id")
public class LancamentoVariavelEntity extends LancamentoEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posicao_id")
    private AtivoPosicaoEntity posicao;

    private BigDecimal quantidade;

    private BigDecimal precoUnitario;
}
