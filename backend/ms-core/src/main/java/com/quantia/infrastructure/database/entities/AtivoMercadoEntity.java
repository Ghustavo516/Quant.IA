package com.quantia.infrastructure.database.entities;

import com.quantia.domain.enums.TipoVariavelEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "ativo_mercado",
        uniqueConstraints = @UniqueConstraint(name = "uk_ativo_mercado_codigo", columnNames = "codigo")
)
public class AtivoMercadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String codigo;

    @Column(nullable = false)
    private String nome;

    private String setor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoVariavelEnum tipoVariavelEnum;
}
