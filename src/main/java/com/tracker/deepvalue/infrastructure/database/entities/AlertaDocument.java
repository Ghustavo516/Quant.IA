package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.CondicaoEnum;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "alerta")
@EntityListeners(AuditingEntityListener.class)
public class AlertaDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carteira")
    private CarteiraDocument carteira;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket")
    private TicketDocument ticket;

    private BigDecimal precoAlvo;

    @Enumerated(EnumType.STRING)
    private CondicaoEnum condicaoEnum;

    @Enumerated(EnumType.STRING)
    private StatusAlertaEnum statusAlertaEnum;

    @CreatedDate
    @Column(updatable = false)
    private LocalDate dataCriacao;
}
