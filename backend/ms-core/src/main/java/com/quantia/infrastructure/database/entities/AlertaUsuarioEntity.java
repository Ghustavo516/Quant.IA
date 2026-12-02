package com.quantia.infrastructure.database.entities;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "alerta_usuario")
public class AlertaUsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idUsuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ativo_mercado_id", nullable = false)
    private AtivoMercadoEntity ativo;

    @Enumerated(EnumType.STRING)
    private TipoCondicaoAlertaEnum condicao;

    @Column(precision = 19, scale = 4)
    private BigDecimal precoAlvo;

    @Enumerated(EnumType.STRING)
    private StatusAlertaEnum status;

    private LocalDateTime dataCriacao;
}
