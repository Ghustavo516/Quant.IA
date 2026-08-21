package com.tracker.deepvalue.infrastructure.database.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "evolucao_rf")
public class EvolucaoRendaFixaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ativo_renda_fixa_id")
    private AtivoRendaFixaEntity ativoRendaFixa;

    private LocalDate data;

    private BigDecimal valorAtualizado;
}
