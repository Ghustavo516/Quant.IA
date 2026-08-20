package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.TipoCondicaoAlertaEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "alerta")
@EntityListeners(AuditingEntityListener.class)
public class AlertaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carteira_id")
    private CarteiraEntity carteira;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private AtivoEntity ticket;

    private BigDecimal precoAlvo;

    @Enumerated(EnumType.STRING)
    private TipoCondicaoAlertaEnum tipoCondicaoAlertaEnum;

    @Enumerated(EnumType.STRING)
    private StatusAlertaEnum statusAlertaEnum;

    @CreatedDate
    @Column(updatable = false)
    private LocalDate dataCriacao;
}
