package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.IndexadorEnum;
import com.tracker.deepvalue.domain.enums.TipoRendaFixaEnum;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "lancamento_rf")
@PrimaryKeyJoinColumn(name = "id")
public class LancamentoRendaFixaEntity extends LancamentoEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoRendaFixaEnum tipoRendaFixaEnum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IndexadorEnum indexadorEnum;

    private BigDecimal valorAplicado;
}
