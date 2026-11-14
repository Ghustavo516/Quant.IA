package com.quantia.infrastructure.database.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "cotacao_mercado")
public class CotacaoMercadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ativo_mercado_id", nullable = false)
    private AtivoMercadoEntity ativo;

    @Column(precision = 19, scale = 4)
    private BigDecimal preco;

    private LocalDateTime data;

    private String fonte;
}
