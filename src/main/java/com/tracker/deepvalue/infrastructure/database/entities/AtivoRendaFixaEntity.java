package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.IndexadorEnum;
import com.tracker.deepvalue.domain.enums.TipoRendaFixaEnum;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@Table(name = "ativo_rf")
@PrimaryKeyJoinColumn(name = "id")
public class AtivoRendaFixaEntity extends AtivoEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoRendaFixaEnum tipoRendaFixaEnum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IndexadorEnum indexadorEnum;

    private BigDecimal taxaContratada;

    private LocalDate dataVencimento;

    @OneToMany(mappedBy = "ativoRendaFixa", fetch = FetchType.LAZY)
    private List<EvolucaoRendaFixaEntity> evolucoes;

    @OneToMany(mappedBy = "ativo", fetch = FetchType.LAZY)
    private List<LancamentoRendaFixaEntity> lancamentos;
}
