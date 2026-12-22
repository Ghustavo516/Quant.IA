package com.quantia.infrastructure.database.entities;

import com.quantia.infrastructure.database.enums.StatusNotificacaoEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "notificacao_alerta",
        uniqueConstraints =
                @UniqueConstraint(name = "uk_notificacao_alerta", columnNames = "alerta_id"),
        indexes = @Index(name = "ix_notificacao_pendente", columnList = "status,disponivel_em"))
public class NotificacaoAlertaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alerta_id", nullable = false)
    private Long alertaId;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(nullable = false, length = 2000)
    private String mensagem;

    @Column(nullable = false, length = 16)
    @Enumerated(EnumType.STRING)
    private StatusNotificacaoEnum status = StatusNotificacaoEnum.PENDENTE;

    @Column(nullable = false)
    private int tentativas;

    @Column(name = "disponivel_em", nullable = false)
    private LocalDateTime disponivelEm = LocalDateTime.now();

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();

    @Column(name = "enviada_em")
    private LocalDateTime enviadaEm;

    @Column(name = "ultima_falha", length = 255)
    private String ultimaFalha;
}
