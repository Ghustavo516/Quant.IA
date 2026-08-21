package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.TipoEventoEnum;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "evento_corp")
public class EventoCorporativoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ativo_variavel_id")
    private AtivoVariavelEntity ativoVariavel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEventoEnum tipoEventoEnum;

    private LocalDate data;

    private BigDecimal valor;
}
