package com.tracker.deepvalue.infrastructure.database.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "lancamento_var")
@PrimaryKeyJoinColumn(name = "id")
public class LancamentoVariavelEntity extends LancamentoEntity {

    private BigDecimal quantidade;

    private BigDecimal precoUnitario;
}
