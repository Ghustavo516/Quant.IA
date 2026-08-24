package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "regra_alerta")
public class RegraAlertaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alerta_id")
    private AlertaEntity alerta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCondicaoAlertaEnum tipoCondicaoAlertaEnum;

    private String parametros;
}
