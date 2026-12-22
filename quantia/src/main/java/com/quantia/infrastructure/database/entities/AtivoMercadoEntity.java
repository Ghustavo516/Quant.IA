package com.quantia.infrastructure.database.entities;

import com.quantia.domain.enums.TipoVariavelEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "ativo_mercado",
       uniqueConstraints = @UniqueConstraint(name = "uk_ativo_codigo", columnNames = "codigo"))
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
