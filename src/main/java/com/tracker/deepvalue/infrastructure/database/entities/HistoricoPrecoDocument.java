package com.tracker.deepvalue.infrastructure.database.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import lombok.Data;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Data
@Entity
@Table(name = "historicoTicket")
@EntityListeners(AuditingEntityListener.class)
public class HistoricoPrecoDocument {


}
