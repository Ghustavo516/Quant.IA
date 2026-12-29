package com.quantia.infrastructure.database.entities;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "alerta_usuario", indexes = {
    @Index(name = "ix_alerta_status_ativo", columnList = "status,ativo_mercado_id"),
    @Index(name = "ix_alerta_usuario", columnList = "id_usuario")})
public class AlertaUsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ativo_mercado_id", nullable = false)
    private AtivoMercadoEntity ativo;

    @Enumerated(EnumType.STRING)
    private TipoCondicaoAlertaEnum condicao;

    @Column(precision = 19, scale = 4)
    private BigDecimal precoAlvo;

    @Column(precision = 19, scale = 4)
    private BigDecimal precoMaximo;

    @Column(length = 3)
    private String moeda = "BRL";

    @Enumerated(EnumType.STRING)
    private StatusAlertaEnum status;

    private LocalDateTime dataCriacao;
}
