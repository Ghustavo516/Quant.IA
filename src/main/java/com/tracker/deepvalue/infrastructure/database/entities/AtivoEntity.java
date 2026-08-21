package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.CategoriaEnum;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Entity
@Table(name = "ativo")
@Inheritance(strategy = InheritanceType.JOINED)
public class AtivoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private BigDecimal precoAtual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaEnum categoriaEnum;

    @OneToMany(mappedBy = "ativo", fetch = FetchType.LAZY)
    private List<AlertaEntity> alertas;

    @OneToMany(mappedBy = "ativo", fetch = FetchType.LAZY)
    private List<MetaEntity> metas;

    @OneToMany(mappedBy = "ativo", fetch = FetchType.LAZY)
    private List<LancamentoEntity> lancamentos;
}
