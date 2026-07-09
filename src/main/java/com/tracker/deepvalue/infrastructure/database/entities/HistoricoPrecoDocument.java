package com.tracker.deepvalue.infrastructure.database.entities;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "historico_ticket")
@EntityListeners(AuditingEntityListener.class)
public class HistoricoPrecoDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private TicketDocument ticket;

    private BigDecimal valor;

    private LocalDateTime datahora;
}