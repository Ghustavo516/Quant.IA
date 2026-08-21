package com.tracker.deepvalue.infrastructure.database.entities;

import com.tracker.deepvalue.domain.enums.CanalNotificacaoEnum;
import com.tracker.deepvalue.domain.enums.StatusNotificacaoEnum;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notificacao")
@EntityListeners(AuditingEntityListener.class)
public class NotificacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alerta_id")
    private AlertaEntity alerta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CanalNotificacaoEnum canalNotificacaoEnum;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime dataEnvio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusNotificacaoEnum statusNotificacaoEnum;
}
