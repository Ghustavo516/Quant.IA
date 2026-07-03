package com.tracker.deepvalue.infrastructure.database.entities;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.util.List;

@Data
@Entity
@Table(name = "ticket")
@EntityListeners(AuditingEntityListener.class)
public class TicketDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private BigDecimal precoAtual;

    @ManyToOne()
    private List<HistoricoPrecoDocument> historicoPreco;
}
