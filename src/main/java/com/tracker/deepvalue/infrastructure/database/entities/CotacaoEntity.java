package com.tracker.deepvalue.infrastructure.database.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "cotacao")
public class CotacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ativo_variavel_id")
    private AtivoVariavelEntity ativoVariavel;

    private LocalDate data;

    private BigDecimal preco;
}
