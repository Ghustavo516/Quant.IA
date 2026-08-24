package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.TipoEventoEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NonNull;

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

    @JoinColumn(name = "tipoEvento")
    @Enumerated(EnumType.STRING)
    private TipoEventoEnum tipoEventoEnum;

    private LocalDate data;

    private BigDecimal preco;
}
